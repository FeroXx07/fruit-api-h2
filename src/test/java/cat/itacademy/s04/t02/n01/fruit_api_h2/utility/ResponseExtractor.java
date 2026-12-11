package cat.itacademy.s04.t02.n01.fruit_api_h2.utility;

import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

public class ResponseExtractor {
    public static <T> T extractResponse(
            ResultActions resultActions,
            ObjectMapper objectMapper,
            Class<T> responseType
    ) throws Exception {

        String content = resultActions.andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readValue(content, responseType);
    }


    public static <T> List<T> extractResponseList(
            ResultActions resultActions,
            ObjectMapper objectMapper,
            Class<T> responseType,
            String rootPath
    ) throws Exception {

        String content = resultActions.andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode root = objectMapper.readTree(content);

        JsonNode data = root.at(rootPath);

        return objectMapper.readerForListOf(responseType)
                .readValue(data);
    }
}
