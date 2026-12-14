import com.flowassist.service.PolicyIndex;
import java.util.List;

/** Dependency-free smoke checks, not a production quality benchmark. */
public class RetrievalSmoke {
    record Case(String query,String expected) {}
    public static void main(String[] args) {
        var index=PolicyIndex.load();
        var cases=List.of(
            new Case("charged twice reimburse me","FIN-REFUND"),
            new Case("unexpected subscription fee on invoice","FIN-INVOICE"),
            new Case("credentials locked out","ACC-RESET"),
            new Case("hacked account unauthorized access","ACC-SECURITY"),
            new Case("service unavailable for everyone","TEC-OUTAGE"),
            new Case("app crashing after upgrade","TEC-BUG"),
            new Case("general support question","GEN-REQUEST"),
            new Case("erase personal data delete account","GEN-PRIVACY"),
            new Case("purple nebula astronomy telescope",null),
            new Case("volcanic geology minerals",null));
        int passed=0;
        for(var c:cases){var hits=index.lexical(c.query(),3,.18);String actual=hits.isEmpty()?null:hits.getFirst().document().id();boolean ok=java.util.Objects.equals(actual,c.expected());if(ok)passed++;System.out.printf("%s | %s | expected=%s actual=%s%n",ok?"PASS":"FAIL",c.query(),c.expected(),actual);}
        var dense=new PolicyIndex(List.of(new PolicyIndex.Document("A","Alpha","one"),new PolicyIndex.Document("B","Beta","two")));
        if(!dense.dense(new double[]{0,1},List.of(new double[]{1,0},new double[]{0,1}),1,.5).getFirst().document().id().equals("B"))throw new AssertionError("Dense ranking failed");
        System.out.println("PASS | dense ranking with synthetic vectors (not an embedding model test)");
        try{PolicyIndex.cosine(new double[]{1},new double[]{1,2});throw new AssertionError("Invalid dimensions accepted");}catch(IllegalArgumentException expected){System.out.println("PASS | mismatched embedding dimensions rejected");}
        System.out.printf("Offline policy retrieval: %d/%d smoke cases passed.%n",passed,cases.size());
        if(passed!=cases.size())throw new AssertionError("Retrieval checks failed");
    }
}
