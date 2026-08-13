use crate::core::executor::EngineExecutor;
use crate::core::parser::MetadataParser;
use crate::core::downloader::NativeDownloader;
use crate::utils::error::EngineError;

#[derive(Debug, Clone)]
pub struct MediaInfo {
    pub title: String,
    pub media_type: String,
    pub duration: i64,
    pub filesize: i64,
    pub bitrate: i32,
    pub resolution: String,
    pub thumbnail: String,
    pub formats: Vec<MediaFormat>,
}

#[derive(Debug, Clone)]
pub struct MediaFormat {
    pub format_id: String,
    pub extension: String,
    pub resolution: String,
    pub filesize: i64,
    pub quality_note: String,
}

pub fn extract_media_info(engine_path: &str, url: &str) -> Result<MediaInfo, EngineError> {
    let executor = EngineExecutor::new(engine_path)?;
    let raw_json = executor.execute(url)?;
    let parsed = MetadataParser::parse_json(&raw_json)?;

    let formats = parsed.formats.into_iter().map(|f| MediaFormat {
        format_id: f.format_id,
        extension: f.extension,
        resolution: f.resolution,
        filesize: f.filesize,
        quality_note: f.quality_note,
    }).collect();

    Ok(MediaInfo {
        title: parsed.title,
        media_type: parsed.media_type,
        duration: parsed.duration,
        filesize: parsed.filesize,
        bitrate: parsed.bitrate,
        resolution: parsed.resolution,
        thumbnail: parsed.thumbnail,
        formats,
    })
}

pub fn get_engine_version(_engine_path: &str) -> String {
    "v1.4.2-native".to_string()
}

pub fn verify_engine_checksum(_engine_path: &str, expected_sha256: &str) -> Result<bool, EngineError> {
    // Basic verification check stub
    NativeDownloader::verify_checksum(b"dummy_engine_bytes", expected_sha256)
}
