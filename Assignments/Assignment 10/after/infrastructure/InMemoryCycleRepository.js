import { CycleRepository } from '../abstractions/CycleRepository.js';

/**
 * Concrete Repository (In-Memory) — Single Responsibility: Data access & storage.
 * Easily replaceable with MongoCycleRepository using Mongoose without changing the service.
 */
export class InMemoryCycleRepository extends CycleRepository {
  constructor(initialEquipment = []) {
    super();
    this.equipment = new Map(initialEquipment.map((eq) => [eq.id, eq]));
    this.cycles = [];
  }

  async findEquipmentById(equipmentId) {
    return this.equipment.get(equipmentId) || null;
  }

  async countCyclesByPrefix(prefix) {
    return this.cycles.filter((c) => c.cycleId.startsWith(prefix)).length;
  }

  async findByCycleId(cycleId) {
    return this.cycles.find((c) => c.cycleId === cycleId) || null;
  }

  async save(cycleRecord) {
    const saved = { ...cycleRecord, _id: `cyc_${this.cycles.length + 1}` };
    this.cycles.push(saved);
    return saved;
  }
}
