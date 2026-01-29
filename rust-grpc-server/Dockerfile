FROM rust:1.74-bullseye AS builder

RUN apt-get update \
    && apt-get install -y protobuf-compiler \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /workspace

COPY rust-grpc-server/Cargo.toml rust-grpc-server/build.rs rust-grpc-server/
COPY proto proto

WORKDIR /workspace/rust-grpc-server
COPY rust-grpc-server/src src

RUN cargo build --release

FROM debian:bullseye-slim

RUN apt-get update \
    && apt-get install -y ca-certificates \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY --from=builder /workspace/rust-grpc-server/target/release/rust-grpc-server /app/rust-grpc-server

EXPOSE 50051

ENTRYPOINT ["/app/rust-grpc-server"]
