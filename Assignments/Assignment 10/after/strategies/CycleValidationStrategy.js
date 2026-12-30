/**
 * Strategy Interface for method-specific sterilization cycle validation.
 * Each concrete strategy encapsulates the clinical acceptance criteria
 * for a single sterilization method.
 */
export class CycleValidationStrategy {
  /** @returns {string} */
  get methodName() {
    throw new Error('CycleValidationStrategy.methodName must be implemented.');
  }

  /**
   * Validates cycle measurements and returns an array of violation messages.
   * @param {object} _cycleData
   * @returns {string[]}
   */
  validate(_cycleData) {
    throw new Error('CycleValidationStrategy.validate() must be implemented.');
  }
}
