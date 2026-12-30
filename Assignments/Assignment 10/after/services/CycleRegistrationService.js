/**
 * Refactored Application Service — Single Responsibility: Orchestrate cycle registration.
 *
 * Applies Dependency Inversion Principle (DIP) via Constructor Injection:
 * depends ONLY on abstractions (`validator`, `cycleRepository`, `notificationSender`),
 * never constructing concrete database or email implementations internally.
 */
export class CycleRegistrationService {
  /**
   * @param {object} deps
   * @param {import('../validators/CycleValidator.js').CycleValidator} deps.validator
   * @param {import('../abstractions/CycleRepository.js').CycleRepository} deps.cycleRepository
   * @param {import('../abstractions/NotificationSender.js').NotificationSender} deps.notificationSender
   */
  constructor({ validator, cycleRepository, notificationSender }) {
    if (!validator || !cycleRepository || !notificationSender) {
      throw new Error(
        'CycleRegistrationService requires validator, cycleRepository, and notificationSender.'
      );
    }
    this.validator = validator;
    this.cycleRepository = cycleRepository;
    this.notificationSender = notificationSender;
  }

  async generateUniqueCycleId() {
    const dateStr = new Date().toISOString().slice(0, 10).replace(/-/g, '');
    const prefix = `CYC-${dateStr}-`;
    const countToday = await this.cycleRepository.countCyclesByPrefix(prefix);
    const candidate = `${prefix}${String(countToday + 1).padStart(3, '0')}`;
    const exists = await this.cycleRepository.findByCycleId(candidate);
    if (exists) {
      return `${prefix}${String(countToday + Math.floor(Math.random() * 900) + 10).padStart(3, '0')}`;
    }
    return candidate;
  }

  async registerCycle(input, operator) {
    // 1. Validate mandatory fields & timestamps
    this.validator.validateMandatoryFields(input);

    // 2. Fetch equipment via Repository abstraction
    const equipment = await this.cycleRepository.findEquipmentById(input.equipmentId);
    if (!equipment) {
      throw new Error(`Equipment ${input.equipmentId} not found in registry.`);
    }

    const start = new Date(input.startTime);
    const end = new Date(input.endTime);
    const durationMinutes = Math.round((end.getTime() - start.getTime()) / (1000 * 60));

    // 3. Validate clinical parameters via Strategy-backed Validator
    const validationResult = this.validator.validateParameters(
      {
        sterilizationMethod: input.sterilizationMethod,
        temperatureRecorded: Number(input.temperatureRecorded),
        pressureRecorded:
          input.pressureRecorded !== undefined && input.pressureRecorded !== ''
            ? Number(input.pressureRecorded)
            : null,
        exposureDuration: Number(input.exposureDuration),
        chemicalIndicator: input.chemicalIndicator || 'Pass',
        biologicalIndicator: input.biologicalIndicator || 'Pass'
      },
      equipment
    );

    const finalOutcome = validationResult.isValid ? input.cycleOutcome || 'Pass' : 'Failed';
    const finalReviewStatus =
      finalOutcome === 'Failed' || finalOutcome === 'Aborted'
        ? 'Investigation Required'
        : 'Pending Review';
    const finalFailureReason = !validationResult.isValid
      ? validationResult.violations.join('; ')
      : input.failureReason || '';

    // 4. Persist cycle via Repository abstraction
    const cycleId = input.cycleId?.trim()
      ? input.cycleId.trim().toUpperCase()
      : await this.generateUniqueCycleId();

    const savedCycle = await this.cycleRepository.save({
      cycleId,
      equipmentId: equipment.equipmentId,
      equipmentName: equipment.name,
      sterilizationMethod: input.sterilizationMethod,
      batchReference: input.batchReference.trim(),
      operatorName: operator.name,
      startTime: start,
      endTime: end,
      durationMinutes,
      temperatureRecorded: Number(input.temperatureRecorded),
      pressureRecorded:
        input.pressureRecorded !== undefined && input.pressureRecorded !== ''
          ? Number(input.pressureRecorded)
          : null,
      exposureDuration: Number(input.exposureDuration),
      chemicalIndicator: input.chemicalIndicator || 'Pass',
      biologicalIndicator: input.biologicalIndicator || 'Pass',
      cycleOutcome: finalOutcome,
      failureReason: finalFailureReason,
      reviewStatus: finalReviewStatus,
      parameterValidation: {
        passedCriteria: validationResult.isValid,
        violations: validationResult.violations,
        strategyUsed: validationResult.strategyUsed
      }
    });

    // 5. Notify via injected NotificationSender abstraction
    const isCritical = finalOutcome === 'Failed' || finalOutcome === 'Aborted';
    const notificationResult = await this.notificationSender.send({
      title: isCritical
        ? `FAILED CYCLE: ${savedCycle.cycleId}`
        : `Cycle Pending Review: ${savedCycle.cycleId}`,
      message: isCritical
        ? `Cycle ${savedCycle.cycleId} on ${equipment.name} failed validation. Reason: ${finalFailureReason}`
        : `New cycle ${savedCycle.cycleId} (${equipment.name}) logged by ${operator.name} awaiting supervisor review.`,
      severity: isCritical ? 'critical' : 'info',
      referenceId: savedCycle.cycleId,
      link: `/cycles/${savedCycle._id}`
    });

    return {
      cycle: savedCycle,
      validation: validationResult,
      notification: notificationResult
    };
  }
}
