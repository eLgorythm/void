use crate::utils::error::EngineError;

pub struct NativeDownloader;

impl NativeDownloader {
    pub fn verify_checksum(file_data: &[u8], expected_sha256: &str) -> Result<bool, EngineError> {
        use sha2::{Sha256, Digest};
        let mut hasher = Sha256::new();
        hasher.update(file_data);
        let result = hasher.finalize();
        let calculated = hex::encode(result);
        if calculated.eq_ignore_ascii_case(expected_sha256) {
            Ok(true)
        } else {
            Err(EngineError::ChecksumMismatch)
        }
    }
}
