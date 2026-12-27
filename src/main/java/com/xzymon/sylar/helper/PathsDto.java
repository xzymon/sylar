package com.xzymon.sylar.helper;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.nio.file.Path;

@Data
@AllArgsConstructor
public class PathsDto {
    private String procDirectory;
    private String outDirectory;
    private Path pathToInputFile;
}
