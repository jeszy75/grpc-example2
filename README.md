# grpc-example

A minimal gRPC example in Java (Greeter service).

Requirements: Java 25, Apache Maven

```bash
mvn compile exec:java@server # start the server (port 50051)
mvn exec:java@client         # run the client in another terminal
```

Testing with [grpcurl](https://github.com/fullstorydev/grpcurl):

```bash
grpcurl -plaintext localhost:50051 list
grpcurl -plaintext -d '{"name": "World"}' localhost:50051 mws.greeter.v1.Greeter/SayHello
```
