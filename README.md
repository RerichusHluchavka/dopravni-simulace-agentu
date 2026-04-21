# Simulátor parkování informovaných a neinformovaných agentů

### Struktura projektu
Projekt je rozdělen do dvou hlavních složek: `matsim` a `vizualizace`.
- `matsim`: Obsahuje kód pro simulaci parkování informovaných a neinformovaných agentů. Tento kód je napsán v jazyce Java a využívá MATSim pro modelování dopravních systémů.
- `vizualizace`: Obsahuje kód pro vizualizaci výsledků simulace. Tento kód je napsán v jazyce Python.

### Spouštění simulace
Simulace se spouští pomocí třídy `RunParkingGame.java` cesta: `matsim/matsim-parking-project/src/main/java/org/matsim/project/parking`. Tato třída spouští samotnou simulaci.

Pro generování vstupních dat existuje třída `CreateParkingPlans.java`. Která generuje plány pro informované a neinformované agenty. Aby tyto vygenerované plány byly použity v simulaci, je potřeba upravit konfigurační soubor `config.xml` cesta: `matsim/matsim-parking-project/scenarios/parking` a upravit v něm následující řádky:

    <module name="plans">
        <param name="inputPlansFile" value="plans-test.xml"/>
    </module>

zde upravit `value` na název vygenerovaného plánu a popřípadě i cestu k němu.

    <module name="controller">
        <param name="lastIteration" value="200"/>
        <param name="outputDirectory" value="output-test"/>
    .
    .
    .
    </module>

zde upravit `value` u `outputDirectory` na název složky, kam se budou ukládat výsledky simulace.

### Spouštění vizualizace
Vizualizace je rozdělena do dvou python notebooků: `vizualizace_celek.ipynb` a `vizualizace_jednotlivec.ipynb`. Tyto notebooky slouží k vizualizaci výsledků simulace pro informované a neinformované agenty. Zde stačí jen v druhé buňce upravit cestu k výsledkům simulace, které chcete vizualizovat.
