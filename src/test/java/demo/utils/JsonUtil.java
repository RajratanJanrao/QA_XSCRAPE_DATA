package test.java.demo.utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;

public class JsonUtil {
    
    public static void writeToJsonFile(String filePath, Object data){
        ObjectMapper mapper = new ObjectMapper();

        try{
            mapper
                .writerWithDefaultPrettyPrinter()
                .writeValue(new File(filePath), data);

            System.out.println("JSON file written successfully at: "+ filePath);

        }catch(IOException e){
            throw new RuntimeException("Failed to write JSON file", e);
        }
    }
}
