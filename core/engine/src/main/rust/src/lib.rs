// Entry point & Module registration for VOID Native Rust Engine
pub mod api;
pub mod core;
pub mod utils;

uniffi::include_scaffolding!("void_engine");

pub use api::media::{extract_media_info, get_engine_version, verify_engine_checksum, MediaInfo, MediaFormat};
pub use utils::error::EngineError;
