# Cross-Module Integration Events

To avoid tight direct references across boundary limits within our Monolith architecture, we've implemented Spring's `ApplicationEventPublisher`. 

The core services publish standard Spring application events which are independently consumed by cross-cutting components like `NotificationService`.

## Events Defined

| Event Class | Publisher Service | Trigger | Payload |
|---|---|---|---|
| `AppointmentCreatedEvent` | `AppointmentService` | New appointment booked. | ID, patient, doctor, date |
| `CheckInCompletedEvent` | `QueueService` | Patient joins the queue. | ticket ID, patient, queue number |
| `LabResultCreatedEvent` | `LabResultService` | Doctor uploads lab result. | test ID, patient, test name |
| `PrescriptionCreatedEvent` | `PrescriptionService` | Doctor prescribes medication. | prescription ID, patient |

## Event Dispatch Flow

1. Service executes local transaction (e.g. saves `Appointment` to database).
2. Service publishes `ApplicationEvent` subclass via `ApplicationEventPublisher`.
3. Spring framework synchronously routes event to `@EventListener` annotated methods.
4. `NotificationService` consumes event, mapping it to a `Notification` entity for the target user.

## Future Extensibility
New subscribers (e.g., Audit Services, SMS dispatchers, Analytics processors) can tap into the same events by simply creating a new `@EventListener` without modifying the core domain logic.
