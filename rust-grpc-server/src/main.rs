use tonic::{transport::Server, Request, Response, Status};
use chrono::Utc;

// Include the generated proto code
pub mod demo {
    tonic::include_proto!("demo");
}

use demo::demo_service_server::{DemoService, DemoServiceServer};
use demo::{HelloRequest, HelloResponse, FibonacciRequest, FibonacciResponse, Language};

#[derive(Debug, Default)]
pub struct DemoServiceImpl {}

#[tonic::async_trait]
impl DemoService for DemoServiceImpl {
    async fn say_hello(
        &self,
        request: Request<HelloRequest>,
    ) -> Result<Response<HelloResponse>, Status> {
        let req = request.into_inner();
        let name = req.name;
        let language = req.language;
        
        // Convert i32 to Language enum and default to EN if not specified
        let lang = Language::try_from(language).unwrap_or(Language::En);
        let greeting = match lang {
            Language::Es => "Hola",
            Language::Fr => "Bonjour",
            _ => "Hello",
        };
        
        let message = format!("{}, {}!", greeting, name);
        let timestamp = Utc::now().to_rfc3339();
        
        println!("Received SayHello request for: {} in language: {:?}", name, language);
        
        Ok(Response::new(HelloResponse { 
            message,
            timestamp,
        }))
    }

    async fn get_fibonacci(
        &self,
        request: Request<FibonacciRequest>,
    ) -> Result<Response<FibonacciResponse>, Status> {
        let digits = request.into_inner().digits;
        
        if digits < 0 {
            return Err(Status::invalid_argument("digits must be non-negative"));
        }
        
        if digits > 93 {
            return Err(Status::invalid_argument(
                "digits must be <= 93 to avoid overflow in i64",
            ));
        }
        
        println!("Received GetFibonacci request for {} digits", digits);
        
        let numbers = calculate_fibonacci(digits as usize);
        
        Ok(Response::new(FibonacciResponse { numbers }))
    }
}

fn calculate_fibonacci(n: usize) -> Vec<i64> {
    if n == 0 {
        return vec![];
    }
    if n == 1 {
        return vec![0];
    }
    
    let mut result = Vec::with_capacity(n);
    result.push(0);
    result.push(1);
    
    for i in 2..n {
        let next = result[i - 1] + result[i - 2];
        result.push(next);
    }
    
    result
}

#[tokio::main]
async fn main() -> Result<(), Box<dyn std::error::Error>> {
    let addr = "[::1]:50051".parse()?;
    let service = DemoServiceImpl::default();

    println!("DemoService gRPC server listening on {}", addr);

    Server::builder()
        .add_service(DemoServiceServer::new(service))
        .serve(addr)
        .await?;

    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_fibonacci() {
        assert_eq!(calculate_fibonacci(0), vec![]);
        assert_eq!(calculate_fibonacci(1), vec![0]);
        assert_eq!(calculate_fibonacci(2), vec![0, 1]);
        assert_eq!(calculate_fibonacci(10), vec![0, 1, 1, 2, 3, 5, 8, 13, 21, 34]);
    }
}

