package com.amazecode.hotel;

import cn.hutool.core.util.ObjectUtil;
import com.amazecode.hotel.service.impl.HotelService;
import org.apache.http.HttpHost;
import org.apache.lucene.queryparser.xml.builders.BooleanQueryBuilder;
import org.apache.lucene.search.BooleanQuery;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.SortOrder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

@SpringBootTest
public class _03Search {
    private RestHighLevelClient client;

    @Autowired
    private HotelService hotelService;

    //查询所有
    @Test
    void matchAll() throws IOException {
        SearchRequest request = new SearchRequest("hotel");

        request.source().query(QueryBuilders.matchAllQuery());

        SearchResponse response = client.search(request, RequestOptions.DEFAULT);

        //解析response
        SearchHits searchHits = response.getHits();
        System.out.println("共查询到:"+searchHits.getTotalHits().value);

        SearchHit[] hits = searchHits.getHits();
        for (SearchHit hit : hits) {
            System.out.println(hit);
        }
    }


    //文本查询
    @Test
    void match() throws IOException {
        SearchRequest request = new SearchRequest("hotel");

        request.source().query(QueryBuilders.matchQuery("all","上海"));

        SearchResponse response = client.search(request, RequestOptions.DEFAULT);

        SearchHits searchHits = response.getHits();
        System.out.println("共查询到:"+searchHits.getTotalHits().value);

        SearchHit[] hits = searchHits.getHits();
        for (SearchHit hit : hits) {
            System.out.println(hit);
        }
    }


    //复合查询
    @Test
    void boolQuery() throws IOException {
        SearchRequest request = new SearchRequest("hotel");

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.termQuery("city","上海"));
        boolQuery.filter(QueryBuilders.rangeQuery("price").gte(100).lte(500));

        request.source().query(boolQuery);

        SearchResponse response = client.search(request, RequestOptions.DEFAULT);

        SearchHits searchHits = response.getHits();
        System.out.println("共查询到:"+searchHits.getTotalHits().value);

        SearchHit[] hits = searchHits.getHits();
        for (SearchHit hit : hits) {
            System.out.println(hit);
        }
    }

    //分页、排序
    @Test
    void pageAndSortQuery() throws IOException {
        int page = 1,size = 5;
        SearchRequest request = new SearchRequest("hotel");

        request.source().query(QueryBuilders.matchAllQuery());
        //分页、排序
        request.source().from((page - 1) * size).size(size);
        request.source().sort("price", SortOrder.ASC);

        SearchResponse response = client.search(request, RequestOptions.DEFAULT);

        SearchHits searchHits = response.getHits();
        System.out.println("共查询到:"+searchHits.getTotalHits().value);

        SearchHit[] hits = searchHits.getHits();
        for (SearchHit hit : hits) {
            System.out.println(hit);
        }
    }



    //高亮查询
    @Test
    void highlighter() throws IOException {
        int page = 1,size = 5;
        SearchRequest request = new SearchRequest("hotel");

        request.source().query(QueryBuilders.matchQuery("name","如家"));

        request.source().highlighter(new HighlightBuilder()
                .field("name")
                .requireFieldMatch(false)
                .preTags("<light>")
                .postTags("</light>")
        );

        SearchResponse response = client.search(request, RequestOptions.DEFAULT);

        SearchHits searchHits = response.getHits();
        System.out.println("共查询到:"+searchHits.getTotalHits().value);

        SearchHit[] hits = searchHits.getHits();
        for (SearchHit hit : hits) {
            System.out.println(hit.getSourceAsString());
            //处理高亮结果
            HighlightField highlightField = hit.getHighlightFields().get("name");

            if (ObjectUtil.isEmpty(highlightField)) continue;
            System.out.println(highlightField.getFragments()[0].string());
        }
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
