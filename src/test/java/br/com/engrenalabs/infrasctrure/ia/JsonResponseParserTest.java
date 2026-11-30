package br.com.engrenalabs.infrasctrure.ia;
import br.com.engrenalabs.domain.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
class JsonResponseParserTest {
    final ObjectMapper mapper = new ObjectMapper();
    final JsonResponseParser parser = new JsonResponseParser(mapper);
    @Test void acceptsFencedJson() {
        var result = parser.parse("Aqui está:\n```json\n{\"sufficient\":false,\"questions\":[{\"text\":\"Qual banco?\",\"reason\":\"Persistência\"}],\"pending\":[]}\n```",InterviewAnalysis.class);
        assertFalse(result.sufficient());
        assertEquals("Qual banco?",result.questions().getFirst().text());
    }
    @Test void rejectsMissingAndWrongTypes() {
        assertThrows(AiResponseException.class,()->parser.parse("{\"sufficient\":true,\"questions\":[]}",InterviewAnalysis.class));
        assertThrows(AiResponseException.class,()->parser.parse("{\"sufficient\":\"true\",\"questions\":[],\"pending\":[]}",InterviewAnalysis.class));
        assertThrows(AiResponseException.class,()->parser.parse("{\"sufficient\":true",InterviewAnalysis.class));
    }
    @Test void retriesInvalidPlanning() throws Exception {
        var req=new Requirement("RF001","Cadastrar veículo","ALTA","CONFIRMADO","Cadastro","Veículo salvo");
        var plan=new Planning("Visão","Objetivos","Público","Escopo","Exclusões",List.of(req),"Atores","Java","Módulos","MVP","Roadmap","Riscos","DER","Pendências");
        String valid=mapper.writeValueAsString(plan);
        var calls=new AtomicInteger();
        PlanningAI ai=prompt -> {
            assertTrue(prompt.contains("acceptanceCriteria"));
            return calls.incrementAndGet()==1?"resposta inválida":valid;
        };
        var adapter=new LangChainAiAdapter(null,ai,null,mapper);
        var context=new ProjectContext("Truck","Frota","Gastos","Empresas","Web",1,List.of("Java"),List.of("Cadastro"),Map.of());
        assertEquals(plan,adapter.plan(context));
        assertEquals(2,calls.get());
    }
    @Test void stopsAfterThreeAttempts() {
        var calls=new AtomicInteger();
        InterviewAI ai=prompt->{calls.incrementAndGet();return "inválido";};
        var adapter=new LangChainAiAdapter(ai,null,null,mapper);
        var context=new ProjectContext("Truck","Frota","Gastos","Empresas","Web",1,List.of("Java"),List.of("Cadastro"),Map.of());
        assertThrows(AiResponseException.class,()->adapter.analyze(context));
        assertEquals(3,calls.get());
    }
}
