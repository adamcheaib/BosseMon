package com.bossemon.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.lang.reflect.Type;
import java.net.URL;

@Slf4j
public class BossemonJsonHandlerUtil
{
	private String FILE_NAME;
	private URL url;

	@Inject
	private Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().setPrettyPrinting().create();

	public BossemonJsonHandlerUtil(String FILE_NAME)
	{
		this.FILE_NAME = FILE_NAME;
		this.url = getClass().getResource(FILE_NAME);
	}

	public <T> T readJson(Type type) throws Exception
	{
		try (Reader reader = new FileReader(url.getPath()))
		{
				T dataFromFile = gson.fromJson(reader, type);

				return dataFromFile;
		} catch (Exception e)
		{
			throw new Exception(e.getMessage());
		}
	}

	public void writeData(Object data)
	{
		try (FileWriter writer = new FileWriter(url.getPath()))
		{
			gson.toJson(data, writer);
		} catch (Exception e)
		{
			throw new RuntimeException(e);
		}
	}
}
