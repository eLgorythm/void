use std::path::Path;
use crate::utils::error::EngineError;

pub struct EngineUpdater;

impl EngineUpdater {
    pub fn validate_and_rotate(base_dir: &str) -> Result<bool, EngineError> {
        let current_path = format!("{}/current", base_dir);
        let new_path = format!("{}/new", base_dir);
        let backup_path = format!("{}/backup", base_dir);

        let new_file = Path::new(&new_path);
        if !new_file.exists() {
            return Err(EngineError::EngineNotFound(new_path));
        }

        // Atomic replacement flow: new -> current, current -> backup
        if Path::new(&current_path).exists() {
            let _ = std::fs::rename(&current_path, &backup_path);
        }

        std::fs::rename(&new_path, &current_path)
            .map_err(|e| EngineError::ExecutionFailed(e.to_string()))?;

        Ok(true)
    }
}
