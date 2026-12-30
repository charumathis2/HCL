import { CycleValidationStrategy } from './CycleValidationStrategy.js';

/**
 * Concrete Strategy #2: Hydrogen Peroxide Gas Plasma (low-temperature sterilization).
 */
export class HydrogenPeroxidePlasmaStrategy extends CycleValidationStrategy {
  get methodName() {
    return 'Hydrogen Peroxide Plasma';
  }

  validate({ temperatureRecorded, pressureRecorded, exposureDuration }) {
    const violations = [];

    if (temperatureRecorded < 45 || temperatureRecorded > 56) {
      violations.push(
        `Plasma cycle temperature ${temperatureRecorded}°C is out of allowable thermal window (45°C - 55°C).`
      );
    }
    if (pressureRecorded !== null && pressureRecorded !== undefined && pressureRecorded > 0.5) {
      violations.push(
        `Chamber vacuum loss detected: pressure ${pressureRecorded} bar exceeded plasma limit (0.5 bar).`
      );
    }
    if (exposureDuration < 28) {
      violations.push(
        `Plasma phase exposure ${exposureDuration} min is below validated standard of 28 min.`
      );
    }

    return violations;
  }
}
