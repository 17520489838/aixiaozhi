package com.atguigu.java.ai.langchain4j.config;

import com.atguigu.java.ai.langchain4j.store.MongoChatMemoryStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

@Configuration
public class XiaozhiAgentConfig {

    @Autowired
    private MongoChatMemoryStore chatMemoryStore;

    @Autowired
    private EmbeddingModel embeddingModel;
    @Bean
    public ChatMemoryProvider chatMemoryProviderXiaozhi(){
        return memoryId  ->
            MessageWindowChatMemory.builder()
                    .id(memoryId)
                    .maxMessages(20)
                    .chatMemoryStore(chatMemoryStore)
                    .build();
    }

   /* @Bean
    ContentRetriever contentRetrieverXiaozhi() {
        // 使用 Java NIO 处理路径（解决中文编码问题）
        String basePath = Paths.get("D:/LC4jziliao/knowledge").toAbsolutePath().toString();

        // 1. 修复路径分隔符（Windows 使用 \）
        String path1 = basePath + File.separator + "医院信息.md";
        String path2 = basePath + File.separator + "科室信息.md";
        String path3 = basePath + File.separator + "神经内科.md";


        Document document1 = FileSystemDocumentLoader.loadDocument(path1);
        Document document2 = FileSystemDocumentLoader.loadDocument(path2);
        Document document3 = FileSystemDocumentLoader.loadDocument(path3);
        List<Document> documents = Arrays.asList(document1, document2, document3);

        // 使用内存向量存储
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        // 使用嵌入模型进行文档向量化并存储
        EmbeddingStoreIngestor.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build()
                .ingest(documents);

// 从嵌入存储中检索和查询内容相关的信息
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .build();

    }*/

    @Autowired
    private EmbeddingStore embeddingStore ;
    @Bean
    ContentRetriever contentRetrieverXiaozhiPincone() {
// 创建一个EmbeddingStoreContentRetriever 对象，用于从嵌入存储中检索内容
        return EmbeddingStoreContentRetriever
                .builder()
// 设置用于生成嵌入向量的嵌入模型
                .embeddingModel(embeddingModel)
// 指定要使用的嵌入存储
                .embeddingStore(embeddingStore)
// 设置最大检索结果数量，这里表示最多返回1 条匹配结果
                .maxResults(1)
// 设置最小得分阈值，只有得分大于等于0 .8 的结果才会被返回
                .minScore(0.8)
// 构建最终的EmbeddingStoreContentRetriever 实例
                .build();
    }


}
