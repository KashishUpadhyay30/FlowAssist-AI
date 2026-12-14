package com.flowassist.service;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class PolicyIndexTest {
    private final PolicyIndex index=PolicyIndex.load();
    @Test void paraphrasedRefund(){assertEquals("FIN-REFUND",index.lexical("charged twice, reimburse me",3,.18).getFirst().document().id());}
    @Test void unknownQueryAbstains(){assertTrue(index.lexical("purple nebula astronomy",3,.18).isEmpty());}
    @Test void denseRanking(){var small=new PolicyIndex(List.of(new PolicyIndex.Document("A","One","one"),new PolicyIndex.Document("B","Two","two")));assertEquals("B",small.dense(new double[]{0,1},List.of(new double[]{1,0},new double[]{0,1}),1,.5).getFirst().document().id());}
    @Test void vectorDimensionMismatch(){assertThrows(IllegalArgumentException.class,()->PolicyIndex.cosine(new double[]{1},new double[]{1,2}));}
}
