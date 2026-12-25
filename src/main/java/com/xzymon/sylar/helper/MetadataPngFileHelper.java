package com.xzymon.sylar.helper;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
public class MetadataPngFileHelper {
	public static final String TAG_GROUP_PNG_IHDR    = "PNG-IHDR";
	public static final String TAG_GROUP_PNG_SRGB    = "PNG-sRGB";
	public static final String TAG_GROUP_EXIF_IFD0   = "Exif IFD0";
	public static final String TAG_GROUP_EXIF_SUBIFD = "Exif SubIFD";
	public static final String TAG_GROUP_XMP         = "XMP";
	public static final String TAG_GROUP_FILE_TYPE   = "File Type";
	public static final String TAG_GROUP_FILE        = "File";

	public static final String TAG_NAME_IMAGE_WIDTH                  = "Image Width";
	public static final String TAG_NAME_IMAGE_HEIGHT                 = "Image Height";
	public static final String TAG_NAME_BITS_PER_SAMPLE              = "Bits Per Sample";
	public static final String TAG_NAME_COLOR_TYPE                   = "Color Type";
	public static final String TAG_NAME_COMPRESSION_TYPE             = "Compression Type";
	public static final String TAG_NAME_FILTER_METHOD                = "Filter Method";
	public static final String TAG_NAME_INTERLACE_METHOD             = "Interlace Method";
	public static final String TAG_NAME_SRGB_RENDERING_INTENT        = "sRGB Rendering Intent";
	public static final String TAG_NAME_ORIENTATION                  = "Orientation";
	public static final String TAG_NAME_DATE_TIME_ORIGINAL           = "Date/Time Original";
	public static final String TAG_NAME_USER_COMMENT                 = "User Comment";
	public static final String TAG_NAME_COLOR_SPACE                  = "Color Space";
	public static final String TAG_NAME_EXIF_IMAGE_WIDTH             = "Exif Image Width";
	public static final String TAG_NAME_EXIF_IMAGE_HEIGHT            = "Exif Image Height";
	public static final String TAG_NAME_XMP_VALUE_COUNT              = "XMP Value Count";
	public static final String TAG_NAME_DETECTED_FILE_TYPE_NAME      = "Detected File Type Name";
	public static final String TAG_NAME_DETECTED_FILE_TYPE_LONG_NAME = "Detected File Type Long Name";
	public static final String TAG_NAME_DETECTED_MIME_TYPE           = "Detected MIME Type";
	public static final String TAG_NAME_EXPECTED_FILE_NAME_EXTENSION = "Expected File Name Extension";
	public static final String TAG_NAME_FILE_NAME                    = "File Name";
	public static final String TAG_NAME_FILE_SIZE                    = "File Size";
	public static final String TAG_NAME_FILE_MODIFIED_DATE           = "File Modified Date";

	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss");
	// Matches java.text.SimpleDateFormat("EEE MMM dd HH:mm:ss Z yyyy") used by metadata-extractor's FileSystemDirectory,
	// e.g. "sob. mar 15 19:41:28 +01:00 2025" under a Polish JVM default locale.
	private static final DateTimeFormatter FILE_MODIFIED_DATE_FORMATTER = DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss XXX yyyy", Locale.getDefault());

	public static LocalDateTime extractDateTimeOriginal(Map<String, ExtractedTagObject> extractedTags) {
		return extractLocalDateTime(extractedTags, TAG_NAME_DATE_TIME_ORIGINAL, DATE_TIME_FORMATTER);
	}

	public static Integer extractImageWidth(Map<String, ExtractedTagObject> extractedTags) {
		return extractPixelsValue(extractedTags, TAG_NAME_IMAGE_WIDTH);
	}

	public static Integer extractImageHeight(Map<String, ExtractedTagObject> extractedTags) {
		return extractPixelsValue(extractedTags, TAG_NAME_IMAGE_HEIGHT);
	}

	public static Integer extractExifImageWidth(Map<String, ExtractedTagObject> extractedTags) {
		return extractPixelsValue(extractedTags, TAG_NAME_EXIF_IMAGE_WIDTH);
	}

	public static Integer extractExifImageHeight(Map<String, ExtractedTagObject> extractedTags) {
		return extractPixelsValue(extractedTags, TAG_NAME_EXIF_IMAGE_HEIGHT);
	}

	public static String extractFileName(Map<String, ExtractedTagObject> extractedTags) {
		ExtractedTagObject fileNameTag = extractedTags.get(TAG_NAME_FILE_NAME);
		return fileNameTag == null ? null : fileNameTag.getValueString();
	}

	public static LocalDateTime extractFileModifiedDate(Map<String, ExtractedTagObject> extractedTags) {
		return extractLocalDateTime(extractedTags, TAG_NAME_FILE_MODIFIED_DATE, FILE_MODIFIED_DATE_FORMATTER);
	}

	private static LocalDateTime extractLocalDateTime(Map<String, ExtractedTagObject> extractedTags, String tagName, DateTimeFormatter formatter) {
		ExtractedTagObject tag = extractedTags.get(tagName);
		if (tag == null) {
			return null;
		}
		return LocalDateTime.parse(tag.getValueString(), formatter);
	}

	private static Integer extractPixelsValue(Map<String, ExtractedTagObject> extractedTags, String tagName) {
		ExtractedTagObject tag = extractedTags.get(tagName);
		if (tag == null) {
			return null;
		}
		String numericPart = tag.getValueString().split(" ")[0];
		return Integer.valueOf(numericPart);
	}

	public static Map<String, ExtractedTagObject> extract(File file) {
		Map<String, ExtractedTagObject> extractedTags = new HashMap<>();
		try {
			Metadata metadata = ImageMetadataReader.readMetadata(file);
			log.info("Extracting metadata from file: " + file.getName());
			// Wyświetlenie wszystkich odczytanych katalogów i tagów
			for (Directory directory : metadata.getDirectories()) {
				for (Tag tag : directory.getTags()) {
					String tagToString = tag.toString();
					ExtractedTagObject extractedTag = createExtractedTag(tagToString);
					extractedTags.put(extractedTag.getName(), extractedTag);
					log.debug(tagToString);
					log.debug("Extracted tag: {}", extractedTag);
				}
			}
		} catch (Exception e) {
			log.error("Error extracting metadata from file: " + file.getName(), e);
			throw new RuntimeException(e);
		}
		return extractedTags;
	}

	@NonNull
	private static ExtractedTagObject createExtractedTag(String tagToString) {
		ExtractedTagObject extractedTag = new ExtractedTagObject();
		String[] splitGroup = tagToString.split("] ");
		if (splitGroup.length > 1) {
			if (splitGroup[0].startsWith("[")) {
				String stringGroup = splitGroup[0].substring(1);
				extractedTag.setGroup(stringGroup);
			}
			String stringTagNameAndValue = splitGroup[1];
			String[] splitTagNameAndValue = stringTagNameAndValue.split(" - ");
			extractedTag.setName(splitTagNameAndValue[0]);
			extractedTag.setValueString(splitTagNameAndValue[1]);
		}
		return extractedTag;
	}
}
