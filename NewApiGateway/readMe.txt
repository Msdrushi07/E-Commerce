Client
  ↓
Gateway receives request
  ↓
[Global Filters]
  → Correlation ID added
  → JWT validated
  → Role checked
  ↓
[Route Matching]
  → Path matched
  ↓
[Route Filters]
  → Rate limiter check
  → Retry logic ready
  → Circuit breaker check
  ↓
[Forward Request]
  → Microservice call
  ↓
[Response]
  → Return to client

A request is considered failed when the downstream service returns a 5xx error, throws an exception, or times out. The circuit breaker automatically detects these conditions and records failures to calculate the failure rate.