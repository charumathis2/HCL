import { CycleValidationStrategy } from './CycleValidationStrategy.js';

/**
 * Concrete Strategy #3: Ethylene Oxide (EtO) gas sterilization.
 * Demonstrates Open/Closed Principle: added without modifying CycleValidator.
 */
export class EthyleneOxideStrategy extends CycleValidationStrategy {
  get methodName() {
    return 'Ethylene Oxide (EtO)';
  }

  validate({ temperatureRecorded, exposureDuration }) {
    const violations = [];

    if (temperatureRecorded < 50 || temperatureRecorded > 60) {
      violations.push(
        `EtO chamber temperature ${temperatureRecorded}°C is out of validated spec (50°C - 60°C).`
      );
    }
    if (exposureDuration < 55) {
      violations.push(
        `EtO gas dwell duration ${exposureDuration} min is below required cycle time (55 min).`
      );
    }

    return violations;
  }
}
