package com.amazecode.hotel;

import cn.hutool.json.JSON;
import cn.hutool.json.JSONUtil;
import com.amazecode.hotel.pojo.Hotel;
import com.amazecode.hotel.pojo.HotelDoc;
import com.amazecode.hotel.service.impl.HotelService;
import org.apache.http.HttpHost;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.common.xcontent.XContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;

@SpringBootTest
public class _02Doc {
    private RestHighLevelClient client;

    @Autowired
    private HotelService hotelService;

    @Test
    void addDoc() throws IOException {
        //准备插入的数据
        Hotel hotel = hotelService.getById(61075);
        HotelDoc hotelDoc = new HotelDoc(hotel);
        //构建请求，指定要插入的索引和id
        IndexRequest request = new IndexRequest("hotel").id(hotel.getId().toString());
        //把数据放入请求
        request.source(JSONUtil.toJsonStr(hotel), XContentType.JSON);

        client.index(request, RequestOptions.DEFAULT);
    }

    @Test
    void findDoc() throws IOException {
        //构建请求，指定要插入的索引和id
        GetRequest request = new GetRequest("hotel").id("61083");

        GetResponse response = client.get(request, RequestOptions.DEFAULT);

        HotelDoc hotelDoc = JSONUtil.toBean(response.getSourceAsString(),HotelDoc.class);
        System.out.println(hotelDoc);
    }

    @Test
    void updateDoc() throws IOException {
        UpdateRequest request = new UpdateRequest("hotel","61083");

        request.doc(
                "price","100",
                "starName","100钻"
        );

        UpdateResponse response = client.update(request, RequestOptions.DEFAULT);
    }


    @Test
    void deleteDoc() throws IOException {
        DeleteRequest deleteRequest = new DeleteRequest("hotel").id("61075");
        DeleteResponse response = client.delete(deleteRequest, RequestOptions.DEFAULT);

        System.out.println("result"+response);
    }

    @Test
    void bulkRequest() throws IOException {
        List<Hotel> hotels = hotelService.list();

        BulkRequest request = new BulkRequest();
        for (Hotel hotel : hotels) {
            HotelDoc hotelDoc = new HotelDoc(hotel);
            IndexRequest indexRequest = new IndexRequest("hotel")
                    .id(hotelDoc.getId().toString())
                    .source(JSONUtil.toJsonStr(hotelDoc),XContentType.JSON);
            request.add(indexRequest);
        }

        BulkResponse response = client.bulk(request, RequestOptions.DEFAULT);
        System.out.println(response);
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
