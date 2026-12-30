import assert from 'node:assert/strict';
import { CycleRegistrationManager } from './before/CycleRegistrationManager.js';
import { CycleValidator } from './after/validators/CycleValidator.js';
import { SteamAutoclaveStrategy } from './after/strategies/SteamAutoclaveStrategy.js';
import { HydrogenPeroxidePlasmaStrategy } from './after/strategies/HydrogenPeroxidePlasmaStrategy.js';
import { EthyleneOxideStrategy } from './after/strategies/EthyleneOxideStrategy.js';
import { InMemoryCycleRepository } from './after/infrastructure/InMemoryCycleRepository.js';
import { SmtpEmailSender } from './after/infrastructure/SmtpEmailSender.js';
import { InAppNotificationSender } from './after/infrastructure/InAppNotificationSender.js';
import { NotificationSender } from './after/abstractions/NotificationSender.js';
import { CycleRegistrationService } from './after/services/CycleRegistrationService.js';

const operator = { name: 'Maya Lin', role: 'Operator' };

const sampleEquipment = [
  { id: 'EQ-01', equipmentId: 'AUT-001', name: 'Getinge Steam Autoclave #1' },
  { id: 'EQ-02', equipmentId: 'PLS-001', name: 'STERRAD 100NX Plasma #1' },
  { id: 'EQ-03', equipmentId: 'ETO-001', name: '3M Steri-Vac EtO #1' }
];

console.log('=== 1. BEFORE (Monolithic CycleRegistrationManager) ===');
const legacyManager = new CycleRegistrationManager();
const legacyResult = legacyManager.registerCycle(
  {
    equipmentId: 'EQ-01',
    sterilizationMethod: 'Steam Autoclave',
    batchReference: 'BATCH-LEGACY-01',
    startTime: '2026-12-30T08:00:00Z',
    endTime: '2026-12-30T08:45:00Z',
    temperatureRecorded: 135,
    pressureRecorded: 2.2,
    exposureDuration: 4
  },
  operator
);
assert.equal(legacyResult.cycle.cycleOutcome, 'Pass');
console.log('Legacy cycle:', legacyResult.cycle.cycleId, '| Outcome:', legacyResult.cycle.cycleOutcome);
console.log('Legacy email sent to:', legacyResult.emailSent.to);

console.log('\n=== 2. AFTER (SRP + Strategy + Constructor Injection with SMTP Email) ===');
const validator = new CycleValidator([
  new SteamAutoclaveStrategy(),
  new HydrogenPeroxidePlasmaStrategy(),
  new EthyleneOxideStrategy()
]);
const repository = new InMemoryCycleRepository(sampleEquipment);
const emailSender = new SmtpEmailSender();

const emailBackedService = new CycleRegistrationService({
  validator,
  cycleRepository: repository,
  notificationSender: emailSender
});

// Strategy #1: Steam Autoclave (Pass)
const steamPass = await emailBackedService.registerCycle(
  {
    equipmentId: 'EQ-01',
    sterilizationMethod: 'Steam Autoclave',
    batchReference: 'BATCH-STM-101',
    startTime: '2026-12-30T09:00:00Z',
    endTime: '2026-12-30T09:45:00Z',
    temperatureRecorded: 135,
    pressureRecorded: 2.15,
    exposureDuration: 4
  },
  operator
);
assert.equal(steamPass.cycle.cycleOutcome, 'Pass');
assert.equal(steamPass.validation.strategyUsed, 'SteamAutoclaveStrategy');
assert.equal(steamPass.notification.channel, 'EMAIL');
console.log('Steam Pass:', steamPass.cycle.cycleId, '| Strategy:', steamPass.validation.strategyUsed, '| Channel:', steamPass.notification.channel);

// Strategy #2: Hydrogen Peroxide Plasma (Fail — vacuum loss & low exposure)
const plasmaFail = await emailBackedService.registerCycle(
  {
    equipmentId: 'EQ-02',
    sterilizationMethod: 'Hydrogen Peroxide Plasma',
    batchReference: 'BATCH-PLS-202',
    startTime: '2026-12-30T10:00:00Z',
    endTime: '2026-12-30T10:20:00Z',
    temperatureRecorded: 50,
    pressureRecorded: 0.9,
    exposureDuration: 20
  },
  operator
);
assert.equal(plasmaFail.cycle.cycleOutcome, 'Failed');
assert.equal(plasmaFail.validation.strategyUsed, 'HydrogenPeroxidePlasmaStrategy');
assert.equal(plasmaFail.validation.violations.length, 2);
assert.equal(plasmaFail.notification.to, 'qa-emergency@hospital.local');
console.log('Plasma Fail:', plasmaFail.cycle.cycleId, '| Strategy:', plasmaFail.validation.strategyUsed, '| Violations:', plasmaFail.validation.violations.length);

// Strategy #3: Ethylene Oxide (EtO) (Pass — proves OCP extension)
const etoPass = await emailBackedService.registerCycle(
  {
    equipmentId: 'EQ-03',
    sterilizationMethod: 'Ethylene Oxide (EtO)',
    batchReference: 'BATCH-ETO-303',
    startTime: '2026-12-30T11:00:00Z',
    endTime: '2026-12-30T12:15:00Z',
    temperatureRecorded: 55,
    exposureDuration: 60
  },
  operator
);
assert.equal(etoPass.cycle.cycleOutcome, 'Pass');
assert.equal(etoPass.validation.strategyUsed, 'EthyleneOxideStrategy');
console.log('EtO Pass:', etoPass.cycle.cycleId, '| Strategy:', etoPass.validation.strategyUsed);

console.log('\n=== 3. SWAPPING DEPENDENCY (InAppNotificationSender instead of SmtpEmailSender) ===');
const inAppSender = new InAppNotificationSender();
const inAppService = new CycleRegistrationService({
  validator,
  cycleRepository: repository,
  notificationSender: inAppSender
});

const inAppResult = await inAppService.registerCycle(
  {
    equipmentId: 'EQ-01',
    sterilizationMethod: 'Steam Autoclave',
    batchReference: 'BATCH-STM-104',
    startTime: '2026-12-30T13:00:00Z',
    endTime: '2026-12-30T13:45:00Z',
    temperatureRecorded: 136,
    pressureRecorded: 2.2,
    exposureDuration: 4,
    biologicalIndicator: 'Fail'
  },
  operator
);
assert.equal(inAppResult.cycle.cycleOutcome, 'Failed');
assert.equal(inAppResult.notification.channel, 'IN_APP');
assert.equal(inAppSender.alerts.length, 1);
console.log('In-App Alert Created:', inAppResult.notification.type, '| Severity:', inAppResult.notification.severity);

console.log('\n=== 4. UNIT-TESTABILITY WITH MOCK/STUB ABSTRACTION ===');
class SpyNotificationSender extends NotificationSender {
  constructor() {
    super();
    this.calls = [];
  }
  async send(notification) {
    this.calls.push(notification);
    return { mocked: true, title: notification.title };
  }
}

const spySender = new SpyNotificationSender();
const testService = new CycleRegistrationService({
  validator,
  cycleRepository: new InMemoryCycleRepository(sampleEquipment),
  notificationSender: spySender
});
await testService.registerCycle(
  {
    equipmentId: 'EQ-01',
    sterilizationMethod: 'Steam Autoclave',
    batchReference: 'BATCH-TEST-01',
    startTime: '2026-12-30T14:00:00Z',
    endTime: '2026-12-30T14:30:00Z',
    temperatureRecorded: 121,
    pressureRecorded: 1.1,
    exposureDuration: 16
  },
  operator
);
assert.equal(spySender.calls.length, 1);
console.log('Spy captured notification:', spySender.calls[0].title);

// Verify invalid timestamp rejection
await assert.rejects(
  () =>
    testService.registerCycle(
      {
        equipmentId: 'EQ-01',
        sterilizationMethod: 'Steam Autoclave',
        batchReference: 'BATCH-BAD-TIME',
        startTime: '2026-12-30T15:00:00Z',
        endTime: '2026-12-30T14:00:00Z',
        temperatureRecorded: 134,
        exposureDuration: 4
      },
      operator
    ),
  /after cycle start time/
);
console.log('Invalid timestamp properly rejected.');

// Verify constructor guard rejects missing abstractions
assert.throws(
  () => new CycleRegistrationService({ validator }),
  /requires validator, cycleRepository, and notificationSender/
);

console.log('\nAll assertions passed successfully!');
