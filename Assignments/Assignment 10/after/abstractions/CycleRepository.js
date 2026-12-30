/**
 * Abstraction (Interface) for sterilization cycle persistence.
 * JavaScript lacks native interfaces, so an abstract base class enforces the contract.
 */
export class CycleRepository {
  findEquipmentById(_equipmentId) {
    throw new Error('CycleRepository.findEquipmentById() must be implemented.');
  }

  countCyclesByPrefix(_prefix) {
    throw new Error('CycleRepository.countCyclesByPrefix() must be implemented.');
  }

  findByCycleId(_cycleId) {
    throw new Error('CycleRepository.findByCycleId() must be implemented.');
  }

  save(_cycleRecord) {
    throw new Error('CycleRepository.save() must be implemented.');
  }
}
