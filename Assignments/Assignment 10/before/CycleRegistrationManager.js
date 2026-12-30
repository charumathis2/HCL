/**
 * ANTI-PATTERN EXAMPLE (Before Refactoring)
 *
 * Grounded in SterileTrack's cycle registration workflow
 * (server/controllers/cycleController.js + server/utils/acceptanceCriteria.js).
 *
 * SRP VIOLATIONS: This single class has three distinct responsibilities
 * (and three separate actors / reasons to change):
 *   1. Validation  — clinical compliance / QA team updates acceptance rules.
 *   2. Database    — backend / DBA team changes schema or migrates DB engine.
 *   3. Email/Alert — ops / communications team changes SMTP provider or templates.
 */

export class CycleRegistrationManager {
  constructor() {
    // Hard-coded concrete dependencies (tight coupling, impossible to unit test in isolation)
    this.db = {
      equipment: new Map([
        ['EQ-01', { id: 'EQ-01', equipmentId: 'AUT-001', name: 'Getinge Steam Autoclave #1' }],
        ['EQ-02', { id: 'EQ-02', equipmentId: 'PLS-001', name: 'STERRAD 100NX Plasma #1' }]
      ]),
      cycles: []
    };
    this.smtpConfig = {
      host: 'smtp.hospital.local',
      port: 587,
      from: 'cssd-alerts@hospital.local'
    };
    this.sentEmails = [];
  }

  registerCycle(input, operator) {
    // ---- Responsibility 1: Validation (mandatory fields + method rules) ----
    if (
      !input.equipmentId ||
      !input.sterilizationMethod ||
      !input.batchReference ||
      !input.startTime ||
      !input.endTime ||
      input.temperatureRecorded === undefined ||
      input.exposureDuration === undefined
    ) {
      throw new Error('Missing mandatory cycle parameters.');
    }

    const start = new Date(input.startTime);
    const end = new Date(input.endTime);
    if (end <= start) {
      throw new Error('Cycle end time must be after cycle start time.');
    }

    // ---- Responsibility 2: Database Access (lookup) ----
    const equipment = this.db.equipment.get(input.equipmentId);
    if (!equipment) {
      throw new Error(`Equipment ${input.equipmentId} not found.`);
    }

    // ---- Responsibility 1 (again!): Method-specific validation mixed in ----
    const violations = [];
    if (input.chemicalIndicator === 'Fail') {
      violations.push('Chemical indicator color change failed.');
    }
    if (input.biologicalIndicator === 'Fail') {
      violations.push('Biological indicator tested positive (spores survived).');
    }

    switch (input.sterilizationMethod) {
      case 'Steam Autoclave':
        if (input.temperatureRecorded < 134 || input.temperatureRecorded > 138) {
          violations.push(`Steam temperature ${input.temperatureRecorded}°C outside 134–138°C.`);
        }
        if (input.pressureRecorded < 2.0) {
          violations.push(`Steam pressure ${input.pressureRecorded} bar below 2.0 bar.`);
        }
        if (input.exposureDuration < 3.5) {
          violations.push(`Exposure ${input.exposureDuration} min below 3.5 min.`);
        }
        break;

      case 'Hydrogen Peroxide Plasma':
        if (input.temperatureRecorded < 45 || input.temperatureRecorded > 56) {
          violations.push(`Plasma temperature ${input.temperatureRecorded}°C outside 45–56°C.`);
        }
        if (input.pressureRecorded > 0.5) {
          violations.push(`Plasma pressure ${input.pressureRecorded} bar exceeds vacuum limit.`);
        }
        if (input.exposureDuration < 28) {
          violations.push(`Exposure ${input.exposureDuration} min below 28 min.`);
        }
        break;

      default:
        throw new Error(`Unsupported sterilization method: ${input.sterilizationMethod}`);
    }

    const isValid = violations.length === 0;
    const outcome = isValid ? 'Pass' : 'Failed';

    // ---- Responsibility 2: Database Access (ID generation + persistence) ----
    const dateStr = new Date().toISOString().slice(0, 10).replace(/-/g, '');
    const seq = String(this.db.cycles.length + 1).padStart(3, '0');
    const cycleRecord = {
      cycleId: `CYC-${dateStr}-${seq}`,
      equipmentId: equipment.equipmentId,
      equipmentName: equipment.name,
      sterilizationMethod: input.sterilizationMethod,
      batchReference: input.batchReference,
      operatorName: operator.name,
      temperatureRecorded: input.temperatureRecorded,
      pressureRecorded: input.pressureRecorded ?? null,
      exposureDuration: input.exposureDuration,
      cycleOutcome: outcome,
      violations
    };
    this.db.cycles.push(cycleRecord);

    // ---- Responsibility 3: Email Sending (formatting + SMTP transport) ----
    const email = {
      from: this.smtpConfig.from,
      to: isValid ? 'supervisor@hospital.local' : 'qa-emergency@hospital.local',
      subject: isValid
        ? `Cycle Pending Review: ${cycleRecord.cycleId}`
        : `CRITICAL — FAILED CYCLE: ${cycleRecord.cycleId}`,
      body: isValid
        ? `Cycle ${cycleRecord.cycleId} on ${equipment.name} logged by ${operator.name}.`
        : `Cycle ${cycleRecord.cycleId} failed validation: ${violations.join('; ')}`
    };
    this.sentEmails.push(email);

    return { cycle: cycleRecord, emailSent: email };
  }
}
