use thiserror::Error;

#[derive(Error, Debug)]
pub enum EngineError {
    #[error("Engine execution failed: {0}")]
    ExecutionFailed(String),

    #[error("Failed to parse metadata: {0}")]
    ParseError(String),

    #[error("Invalid engine binary: {0}")]
    InvalidEngine(String),

    #[error("Engine checksum mismatch")]
    ChecksumMismatch,

    #[error("Engine binary not found at path: {0}")]
    EngineNotFound(String),

    #[error("Engine execution timed out")]
    Timeout,

    #[error("Invalid response from engine: {0}")]
    InvalidResponse(String),
}
