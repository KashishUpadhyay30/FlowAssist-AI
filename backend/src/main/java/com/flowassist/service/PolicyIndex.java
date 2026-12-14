package com.flowassist.service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;

/** Small immutable, in-memory index of synthetic policy sections. No external dependency. */
public final class PolicyIndex {
    public record Document(String id, String title, String text) {
        public String searchable() { return title + " " + text; }
    }
    public record Hit(Document document, double similarity) {}
    private static final Pattern WORD = Pattern.compile("[a-z0-9]+");
    private static final Set<String> STOP = Set.of("a","an","the","and","or","to","for","of","in","on","is","are","was","were","be","i","my","me","we","our","it","its","this","that","with","please","can","could","have","has","do","does","need","help","must","before","any","by","not","only","user","users");
    private static final Map<String,String> ALIAS = Map.ofEntries(
        Map.entry("charged","charge"),Map.entry("charges","charge"),Map.entry("twice","duplicate"),Map.entry("double","duplicate"),
        Map.entry("reimbursement","refund"),Map.entry("reimbursements","refund"),Map.entry("reimburse","refund"),Map.entry("money","payment"),
        Map.entry("signin","login"),Map.entry("signing","login"),Map.entry("logging","login"),Map.entry("forgot","forgotten"),
        Map.entry("passwords","password"),Map.entry("credentials","password"),Map.entry("unavailable","outage"),Map.entry("downtime","outage"),
        Map.entry("crashes","crash"),Map.entry("crashing","crash"),Map.entry("errors","error"),Map.entry("fees","fee"),Map.entry("invoices","invoice"),
        Map.entry("hacked","compromised"),Map.entry("hacking","compromised"),Map.entry("erasure","deletion"),Map.entry("delete","deletion"));
    private final List<Document> documents;
    private final Map<String,Double> idf;
    private final List<Map<String,Double>> vectors;
    public PolicyIndex(List<Document> docs) {
        if (docs.isEmpty()) throw new IllegalArgumentException("Empty policy index");
        documents=List.copyOf(docs);
        if (documents.stream().map(Document::id).distinct().count()!=documents.size()) throw new IllegalArgumentException("Duplicate policy ID");
        Map<String,Integer> df=new HashMap<>();
        for (var doc:documents) for (var word:counts(doc.searchable()).keySet()) df.merge(word,1,Integer::sum);
        Map<String,Double> weights=new HashMap<>();
        df.forEach((word,n)->weights.put(word,Math.log((1.0+documents.size())/(1+n))+1));
        idf=Map.copyOf(weights);
        vectors=documents.stream().map(d->vector(d.searchable())).toList();
    }
    public static PolicyIndex load() {
        try (var input=PolicyIndex.class.getResourceAsStream("/policies/index.tsv")) {
            if(input==null) throw new IllegalStateException("Missing policy index");
            try(var reader=new BufferedReader(new InputStreamReader(input,StandardCharsets.UTF_8))) {
                return new PolicyIndex(reader.lines().filter(s->!s.isBlank()).map(s->{
                    String[] fields=s.split("\t",3);
                    if(fields.length!=3) throw new IllegalArgumentException("Invalid policy row");
                    return new Document(fields[0],fields[1],fields[2]);
                }).toList());
            }
        } catch(IOException e) { throw new UncheckedIOException(e); }
    }
    public List<Document> documents(){return documents;}
    private static Map<String,Integer> counts(String text) {
        var m=WORD.matcher(text.toLowerCase(Locale.ROOT)); var counts=new HashMap<String,Integer>();
        while(m.find()) { String w=m.group(); if(!STOP.contains(w)) counts.merge(ALIAS.getOrDefault(w,w),1,Integer::sum); }
        return counts;
    }
    private Map<String,Double> vector(String text) {
        Map<String,Double> v=new HashMap<>();
        counts(text).forEach((word,n)->{if(idf.containsKey(word))v.put(word,(1+Math.log(n))*idf.get(word));});
        return v;
    }
    private static double cosine(Map<String,Double> a,Map<String,Double> b) {
        double aa=a.values().stream().mapToDouble(x->x*x).sum(), bb=b.values().stream().mapToDouble(x->x*x).sum();
        if(aa==0||bb==0)return 0;
        return a.entrySet().stream().mapToDouble(e->e.getValue()*b.getOrDefault(e.getKey(),0.0)).sum()/Math.sqrt(aa*bb);
    }
    public static double cosine(double[] a,double[] b) {
        if(a.length==0||a.length!=b.length) throw new IllegalArgumentException("Embedding dimension mismatch");
        double dot=0,aa=0,bb=0;
        for(int i=0;i<a.length;i++){dot+=a[i]*b[i];aa+=a[i]*a[i];bb+=b[i]*b[i];}
        if(aa==0||bb==0||!Double.isFinite(dot)||!Double.isFinite(aa)||!Double.isFinite(bb)) throw new IllegalArgumentException("Invalid embedding");
        return Math.max(-1,Math.min(1,dot/Math.sqrt(aa*bb)));
    }
    public List<Hit> lexical(String query,int k,double threshold) {
        var q=vector(query); var hits=new ArrayList<Hit>();
        for(int i=0;i<documents.size();i++) hits.add(new Hit(documents.get(i),cosine(q,vectors.get(i))));
        return rank(hits,k,threshold);
    }
    public List<Hit> dense(double[] query,List<double[]> embeddings,int k,double threshold) {
        if(embeddings.size()!=documents.size())throw new IllegalArgumentException("Embedding count mismatch");
        var hits=new ArrayList<Hit>();
        for(int i=0;i<documents.size();i++)hits.add(new Hit(documents.get(i),cosine(query,embeddings.get(i))));
        return rank(hits,k,threshold);
    }
    private static List<Hit> rank(List<Hit> hits,int k,double threshold) {
        return hits.stream().filter(h->h.similarity()>=threshold && h.similarity()>0)
            .sorted(Comparator.comparingDouble(Hit::similarity).reversed().thenComparing(h->h.document().id())).limit(k).toList();
    }
}
