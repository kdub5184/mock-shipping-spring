# mock-shipping-spring

Spring Boot service used by the AI Engineering Pod POC. It calls the C++ rating service.

- `GET /health`
- `GET /ship/quote?weight=10`

The starter service intentionally does **not** expose `deliveryClassification`; that is the sample cross-repository feature for the agent team.
