package com.flowassist.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

@Service
public class PolicyRetrieval {
    public record Result(String mode,List<PolicyIndex.Hit> hits) {}
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown=true)
    public record EmbedResponse(List<double[]> embeddings) {}
    private final PolicyIndex index=PolicyIndex.load();
    private final ObjectMapper mapper;
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private final boolean enabled;
    private final String baseUrl,model;
    private final double threshold;
    private List<double[]> cached;
    public PolicyRetrieval(ObjectMapper mapper,
        @Value("${flowassist.rag.ollama.enabled:false}") boolean enabled,
        @Value("${flowassist.rag.ollama.url:http://localhost:11434}") String baseUrl,
        @Value("${flowassist.rag.ollama.model:nomic-embed-text}") String model,
        @Value("${flowassist.rag.dense.threshold:0.50}") double threshold) {
        this.mapper=mapper;this.enabled=enabled;this.baseUrl=baseUrl.replaceAll("/+$","");this.model=model;this.threshold=threshold;
    }
    public Result retrieve(String text) {
        if(!enabled)return lexical(text,"LEXICAL_TFIDF");
        try {
            var docs=documentEmbeddings();
            var query=embed(List.of(text)).getFirst();
            return new Result("OLLAMA_DENSE",index.dense(query,docs,3,threshold));
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            return lexical(text,"LEXICAL_FALLBACK");
        } catch(Exception e) { return lexical(text,"LEXICAL_FALLBACK"); }
    }
    private Result lexical(String text,String mode){return new Result(mode,index.lexical(text,3,0.18));}
    private synchronized List<double[]> documentEmbeddings() throws Exception {
        if(cached==null)cached=embed(index.documents().stream().map(PolicyIndex.Document::searchable).toList());
        return cached;
    }
    private List<double[]> embed(List<String> input) throws Exception {
        var body=mapper.writeValueAsString(Map.of("model",model,"input",input));
        var req=HttpRequest.newBuilder(URI.create(baseUrl+"/api/embed")).timeout(Duration.ofSeconds(25))
            .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var response=http.send(req,HttpResponse.BodyHandlers.ofString());
        if(response.statusCode()!=200)throw new IllegalStateException("Embedding service error");
        var result=mapper.readValue(response.body(),EmbedResponse.class);
        if(result.embeddings()==null||result.embeddings().size()!=input.size())throw new IllegalStateException("Invalid embeddings");
        for(var vector:result.embeddings())PolicyIndex.cosine(vector,vector);
        return result.embeddings();
    }
}
