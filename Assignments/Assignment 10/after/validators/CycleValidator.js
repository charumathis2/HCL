/**
 * Strategy Context — Single Responsibility: Validate sterilization cycle inputs
 * and delegate method-specific checks to interchangeable CycleValidationStrategy instances.
 */
export class CycleValidator {
  /**
   * @param {import('../strategies/CycleValidationStrategy.js').CycleValidationStrategy[]} strategies
   */
  constructor(strategies = []) {
    this.strategies = new Map();
    strategies.forEach((strategy) => this.registerStrategy(strategy));
  }

  registerStrategy(strategy) {
    this.strategies.set(strategy.methodName, strategy);
  }

  setStrategy(strategy) {
    this.registerStrategy(strategy);
  }

  validateMandatoryFields(input) {
    const missing = [];
    const required = [
      'equipmentId',
      'sterilizationMethod',
      'batchReference',
      'startTime',
      'endTime',
      'temperatureRecorded',
      'exposureDuration'
    ];

    for (const field of required) {
      if (input[field] === undefined || input[field] === null || input[field] === '') {
        missing.push(field);
      }
    }

    if (missing.length > 0) {
      throw new Error(`Missing mandatory cycle parameters: ${missing.join(', ')}.`);
    }

    const start = new Date(input.startTime);
    const end = new Date(input.endTime);
    if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime())) {
      throw new Error('Invalid startTime or endTime format.');
    }
    if (end <= start) {
      throw new Error('Cycle end time must be after cycle start time.');
    }
  }

  validateParameters(cycleData, equipment = null) {
    const violations = [];

    // 1. Common indicator checks
    if (cycleData.chemicalIndicator === 'Fail') {
      violations.push('Chemical indicator color change failed to confirm sterilization exposure.');
    }
    if (cycleData.biologicalIndicator === 'Fail') {
      violations.push(
        'Biological indicator incubation tested positive (spores survived). Critical failure.'
      );
    }

    // 2. Optional equipment-specific threshold overrides
    if (equipment && equipment.acceptanceCriteria) {
      const { temperatureMin, temperatureMax, pressureMin, pressureMax, durationMin } =
        equipment.acceptanceCriteria;

      if (temperatureMin !== undefined && cycleData.temperatureRecorded < temperatureMin) {
        violations.push(
          `Temperature ${cycleData.temperatureRecorded}°C is below equipment minimum ${temperatureMin}°C.`
        );
      }
      if (temperatureMax !== undefined && cycleData.temperatureRecorded > temperatureMax) {
        violations.push(
          `Temperature ${cycleData.temperatureRecorded}°C exceeds equipment maximum ${temperatureMax}°C.`
        );
      }
      if (
        pressureMin !== undefined &&
        cycleData.pressureRecorded !== null &&
        cycleData.pressureRecorded !== undefined &&
        cycleData.pressureRecorded < pressureMin
      ) {
        violations.push(
          `Pressure ${cycleData.pressureRecorded} bar is below equipment minimum ${pressureMin} bar.`
        );
      }
      if (
        pressureMax !== undefined &&
        cycleData.pressureRecorded !== null &&
        cycleData.pressureRecorded !== undefined &&
        cycleData.pressureRecorded > pressureMax
      ) {
        violations.push(
          `Pressure ${cycleData.pressureRecorded} bar exceeds equipment maximum ${pressureMax} bar.`
        );
      }
      if (durationMin !== undefined && cycleData.exposureDuration < durationMin) {
        violations.push(
          `Exposure duration ${cycleData.exposureDuration} min is below required minimum ${durationMin} min.`
        );
      }

      if (violations.length > 0) {
        return { isValid: false, violations, strategyUsed: 'EquipmentOverride' };
      }
    }

    // 3. Delegate method-specific validation to the registered Strategy
    const strategy = this.strategies.get(cycleData.sterilizationMethod);
    if (!strategy) {
      throw new Error(`No validation strategy registered for "${cycleData.sterilizationMethod}".`);
    }

    violations.push(...strategy.validate(cycleData));

    return {
      isValid: violations.length === 0,
      violations,
      strategyUsed: strategy.constructor.name
    };
  }
}
