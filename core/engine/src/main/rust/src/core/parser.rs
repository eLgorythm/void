use serde::{Deserialize, Serialize};
use crate::utils::error::EngineError;

#[derive(Serialize, Deserialize, Debug)]
pub struct RawMediaInfo {
    pub title: String,
    pub media_type: String,
    pub duration: i64,
    pub filesize: i64,
    pub bitrate: i32,
    pub resolution: String,
    pub thumbnail: String,
    pub formats: Vec<RawMediaFormat>,
}

#[derive(Serialize, Deserialize, Debug)]
pub struct RawMediaFormat {
    pub format_id: String,
    pub extension: String,
    pub resolution: String,
    pub filesize: i64,
    pub quality_note: String,
}

pub struct MetadataParser;

impl MetadataParser {
    pub fn parse_json(json_str: &str) -> Result<RawMediaInfo, EngineError> {
        serde_json::from_str::<RawMediaInfo>(json_str)
            .map_err(|e| EngineError::ParseError(e.to_string()))
    }
}
