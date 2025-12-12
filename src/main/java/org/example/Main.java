package org.example;

import org.apache.jena.ontology.*;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.*;
import org.apache.jena.riot.Lang;
import org.apache.jena.riot.RDFDataMgr;

import java.io.InputStream;
import java.util.function.Function;

public class Main {

    public static void main(String[] args) {

        String NS = "http://www.semanticweb.org/varte/ontologies/2025/10/untitled-ontology-5#";

        OntModel model = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM_MICRO_RULE_INF);

        try (InputStream in = Main.class.getClassLoader().getResourceAsStream("web-service-ont.ttl")) {
            if (in == null) {
                System.out.println("Файл не найден в ресурсах.");
                return;
            }
            RDFDataMgr.read(model, in, Lang.TURTLE);
        } catch (Exception e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
            return;
        }

        System.out.println("Онтология успешно загружена\n\n");


        System.out.println("\nВсе пользователи:\n");

        OntClass user = model.getOntClass(NS + "Пользователь");

        if (user != null) {
            user.listInstances().forEachRemaining(ind ->
                    System.out.println(" - " + ((Individual) ind).getLocalName())
            );
        }


        System.out.println("\nПользователи в семье Ивановы:\n");

        Property joins = model.getProperty(NS + "вступаетВ");
        Resource ivanovy = model.getResource(NS + "Ивановы");

        ResIterator ivanovyUsers = model.listSubjectsWithProperty(joins, ivanovy);

        while (ivanovyUsers.hasNext()) {
            Resource s = ivanovyUsers.next();
            System.out.println(" - " + s.getLocalName());
        }

        System.out.println("\nВсе события пользователя Андрей Иванов\n");

        Property creates = model.getProperty(NS + "создает");
        Resource event = model.getResource(NS + "Событие");

        ResIterator andreyIvanovEvents = model.listSubjectsWithProperty(creates, event);

        while (andreyIvanovEvents.hasNext()) {
            Resource s = ivanovyUsers.next();
            System.out.println(" - " + s.getLocalName());
        }

        String ivanovyUsersQuery = """
                PREFIX : <http://www.semanticweb.org/varte/ontologies/2025/10/untitled-ontology-5#>
                
                SELECT ?user
                WHERE {
                  ?user a :Пользователь .
                  ?user :вступаетВ :Ивановы .
                }
                """;

        runSelectQuery(
                model,
                "SPARQL: пользователи, состоящие в семье Ивановы",
                ivanovyUsersQuery,
                sol -> sol.getResource("user").getLocalName()
        );

        String andreyIvanovChats = """
                PREFIX : <http://www.semanticweb.org/varte/ontologies/2025/10/untitled-ontology-5#>
                
                SELECT ?chat
                WHERE {
                  ?chat a :ЧатСобытия .
                  ?chat :позволяетОбщаться :АндрейИванов .
                }
                """;

        runSelectQuery(
                model,
                "SPARQL: все чаты пользователя Андрей Иванов",
                andreyIvanovChats,
                sol -> sol.getResource("chat").getLocalName()
        );
    }

    private static void runSelectQuery(Model model, String title, String queryString, Function<QuerySolution, String> formatter) {
        System.out.println("\n" + title + ":\n");
        Query query = QueryFactory.create(queryString);
        try (QueryExecution qexec = QueryExecutionFactory.create(query, model)) {
            ResultSet results = qexec.execSelect();
            if (!results.hasNext()) {
                System.out.println(" (нет результатов)");
                return;
            }
            while (results.hasNext()) {
                System.out.println(" - " + formatter.apply(results.next()));
            }
        }
    }
}
