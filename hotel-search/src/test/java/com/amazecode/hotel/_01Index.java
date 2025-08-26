package com.amazecode.hotel;

import org.apache.http.HttpHost;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.support.master.AcknowledgedResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.client.indices.GetIndexResponse;
import org.elasticsearch.common.xcontent.XContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class _01Index {
    private RestHighLevelClient client;

    //新增
    @Test
    void createIndex() throws IOException {
        //创建创建索引的请求
        CreateIndexRequest request = new CreateIndexRequest("test_index");
        //给出请求体
        request.source("{\n" +
                "  \"mappings\": {\n" +
                "    \"properties\": {\n" +
                "      \"username\":{\n" +
                "        \"type\": \"text\",\n" +
                "        \"analyzer\": \"ik_smart\"\n" +
                "      },\n" +
                "      \"password\":{\n" +
                "        \"type\": \"keyword\",\n" +
                "        \"index\": false\n" +
                "      }\n" +
                "    }\n" +
                "  }\n" +
                "}", XContentType.JSON);
        //发送请求,indices()代表这个操作是对索引做的
        client.indices().create( request, RequestOptions.DEFAULT);
    }

    //查询
    @Test
    void findIndex() throws IOException {
        GetIndexRequest request = new GetIndexRequest("test_index");
        boolean exists = client.indices().exists(request, RequestOptions.DEFAULT);
        GetIndexResponse response = client.indices().get(request, RequestOptions.DEFAULT);
        System.out.println("result:"+exists);
        System.out.println("index:");
        System.out.println(response.getMappings());
    }

    //删除
    @Test
    void deleteIndex() throws IOException {
        DeleteIndexRequest request = new DeleteIndexRequest("test_index");
        AcknowledgedResponse delete = client.indices().delete(request, RequestOptions.DEFAULT);
        System.out.println("result:"+delete);
    }


    @BeforeEach
    void setUp() {
        //创建连接
        client = new RestHighLevelClient(
                RestClient.builder(
                        new HttpHost("192.168.176.135", 9200, "http")));
    }

     @AfterEach
    void tearDown() throws Exception {
        //关闭连接
        client.close();
    }
}
