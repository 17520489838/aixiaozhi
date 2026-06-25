package com.atguigu.java.ai.langchain4j ;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.WanxImageModel;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.image.Image;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev .langchain4j .model .openai .OpenAiChatModel ;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import net.bytebuddy.agent.VirtualMachine;
import org .junit .jupiter .api .Test ;
import org.springframework.beans.factory.annotation.Autowired;
import org .springframework .boot .test .context .SpringBootTest ;

import java.awt.*;
import java.io.File;
import java.net.URI;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

@SpringBootTest
public class LLMTest {
    /**
     * gpt-4o-mini语言模型接入测试
     */
    @Test
    public void testGPTDemo() {
//初始化模型
        OpenAiChatModel model = OpenAiChatModel.builder()
//LangChain4j提供的代理服务器，该代理服务器会将演示密钥替换成真实密钥， 再将请求转发给OpenAI API

//.baseUrl("http://langchain4j.dev/demo/openai/v1") //设置模型api地址（如果apiKey="demo "，则可省略baseUrl的配置）
                .apiKey("demo ") //设置模型apiKey
                .modelName("gpt-4o-mini") //设置模型名称
                .build();
//向模型提问
        String answer = model.chat("你好");
//输出结果
        System .out .println (answer);
    }
    /**
     * 整合SpringBoot
     */
    @Autowired
    private OpenAiChatModel openAiChatModel ;
    @Test
    public void testSpringBoot() {
//向模型提问
        String answer = openAiChatModel.chat("你好");
//输出结果
        System .out .println (answer);
    }

    /**
     * 通义千问大模型
     */
    @Autowired
    private QwenChatModel qwenChatModel ;
    @Test
    public void testDashScopeQwen() {
//向模型提问
        String answer = qwenChatModel.chat("你好");
//输出结果
        System .out .println (answer);
    }

    @Test
    public void testDashScopeWanx(){
        WanxImageModel wanxImageModel = WanxImageModel.builder ()
                .modelName("wanx2.1-t2i-plus")
                .apiKey(System.getenv("MY_AI_LANGCHAIN4J_KEY"))
                .build();
        Response<Image> response = wanxImageModel.generate("奇幻森林精灵：在一片弥漫着轻柔薄雾的古老森林深处，阳光透过茂密枝叶洒下金色光斑。一位身材娇小、长着透明薄翼的精灵少女站在一朵硕大的蘑菇上。她 有着海藻般的绿色长发，发间点缀着蓝色的小花，皮肤泛着珍珠般的微光。身上穿着由翠绿树叶和白色藤蔓编织而成的 连衣裙，手中捧着一颗散发着柔和光芒的水晶球，周围环绕着五彩斑斓的蝴蝶，脚下是铺满苔藓的地面，蘑菇和蕨类植 物丛生，营造出神秘而梦幻的氛围。");
        URI url = response.content().url();
        System.out.println(url);
    }

    @Autowired
    private EmbeddingStore embeddingStore ;
    @Autowired
    private EmbeddingModel embeddingModel ;

    /**
     * 将文本转换成向量，然后存储到pinecone中
     *
     * 参考：
     * https://docs.langchain4j.dev/tutorials/embedding-stores
     */
    @Test
    public void testPineconeEmbeded () {
//将文本转换成向量
        TextSegment segment1 = TextSegment .from ("我喜欢羽毛球");
        Embedding embedding1 = embeddingModel.embed (segment1).content();
//存入向量数据库
        embeddingStore .add(embedding1,segment1);
        TextSegment segment2 = TextSegment.from ("今天天气很好");
        Embedding embedding2 = embeddingModel.embed (segment2).content();
        embeddingStore .add(embedding2 , segment2);
    }

    @Test
    public void testUploadKnowledgeLibrary() {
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
//文本向量化并存入向量数据库：将每个片段进行向量化，得到一个嵌入向量
        EmbeddingStoreIngestor
                .builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .build()
                .ingest(documents);
    }


}
