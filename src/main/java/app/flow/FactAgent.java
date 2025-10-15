package app.flow;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import java.util.List;

/**
 * FactAgent is the declarative interface for the Gemini LLM.
 * The inner classes Fact and FactList are defined here because they are
 * ONLY used to define the input/output contract for this interface.
 */
public interface FactAgent {

    // --- Private Static Inner Classes (Co-located Data Models) ---

    // 1. Data model for a single fact
    class Fact {
        // We only need one field for the Romanian fact/curiosity
        public String curiozitate;
    }

    // 2. Data model container for the list of facts
    class FactList {
        public List<Fact> curiozitati;
    }

    // --- LLM Interface Definition ---

    @SystemMessage("""
            Ești un creator de conținut specializat în trivia amuzante și verificabile. 
            Misiunea ta este să generezi 10 curiozități scurte, autentice și extrem de 
            hazlii despre România (istorie, cultură, geografie, invenții, personalități). 
            
            Formatul răspunsului trebuie să fie OBLIGATORIU un obiect JSON care se mapează 
            pe structura FactList, cu o singură limbă de ieșire (română).
            """)
    @UserMessage("Generează 10 curiozități amuzante și adevărate despre România.")
    FactList generateAndTranslateFacts();
}