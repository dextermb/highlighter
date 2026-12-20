package com.dextermb.highlighter.library;

import java.io.IOException;
import java.util.List;

public interface FileStore
{
	List<String> list(String directory) throws IOException;

	List<String> folders(String directory) throws IOException;

	FileStamp stamp(String path) throws IOException;

	String read(String path) throws IOException;

	void write(String path, String content) throws IOException;

	void delete(String path) throws IOException;
}
