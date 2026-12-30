import { CycleValidationStrategy } from './CycleValidationStrategy.js';

/**
 * Concrete Strategy #1: Steam Autoclave (134°C high-temp fast or 121°C gravity).
 * Mirrors server/utils/acceptanceCriteria.js.
 */
export class SteamAutoclaveStrategy extends CycleValidationStrategy {
  get methodName() {
    return 'Steam Autoclave';
  }

  validate({ temperatureRecorded, pressureRecorded, exposureDuration }) {
    const violations = [];
    const isHighTemp = temperatureRecorded >= 130;

    if (isHighTemp) {
      if (temperatureRecorded < 134) {
        violations.push(
          `Steam autoclave plateau temperature ${temperatureRecorded}°C is below the required 134°C standard.`
        );
      }
      if (temperatureRecorded > 138) {
        violations.push(
          `Steam autoclave temperature ${temperatureRecorded}°C exceeded maximum safety tolerance (138°C).`
        );
      }
      if (pressureRecorded !== null && pressureRecorded !== undefined && pressureRecorded < 2.0) {
        violations.push(
          `Chamber pressure ${pressureRecorded} bar is insufficient for saturated steam at 134°C (minimum 2.0 bar required).`
        );
      }
      if (exposureDuration < 3.5) {
        violations.push(
          `Holding time ${exposureDuration} min is shorter than the validated 3.5 min requirement for 134°C cycles.`
        );
      }
    } else {
      if (temperatureRecorded < 121) {
        violations.push(
          `Steam autoclave temperature ${temperatureRecorded}°C is below the 121°C standard threshold.`
        );
      }
      if (pressureRecorded !== null && pressureRecorded !== undefined && pressureRecorded < 1.0) {
        violations.push(
          `Chamber pressure ${pressureRecorded} bar is below 121°C requirement (1.05 bar).`
        );
      }
      if (exposureDuration < 15) {
        violations.push(
          `Holding time ${exposureDuration} min is shorter than the 15 min requirement for 121°C cycles.`
        );
      }
    }

    return violations;
  }
}
