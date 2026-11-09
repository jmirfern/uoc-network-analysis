# Mapa de l'exercici 1.3

El mapa s'ha generat amb **Gephi Toolkit 0.10.1**, amb els mòduls de Gephi executats des de Java sense interfície gràfica. El notebook carrega el resultat ja generat; no necessita Java ni accés a Internet per tornar a mostrar-lo.

- `reposts_louvain.gexf`: G_lcc exportat des de NetworkX amb pesos sumats, comunitats, colors, mides i forces. Es pot obrir a Gephi o Gephi Lite.
- `reposts_gephi.gexf`: el mateix graf després de la disposició de Gephi, amb les posicions.
- `reposts_gephi.svg`: exportació vectorial de Gephi.
- `reposts_interactiu.html`: visor autocontingut, també integrat a la cel·la 23.
- `metadata.json` i `manifest.json`: identificació dels perfils i signatura del graf i la partició.

## Procediment reproduïble

1. Executa les cel·les de biblioteques, 1.1 i 1.2, i la cel·la 23 fins a l'exportació GEXF. En regenerar un mapa que falta, la cel·la s'atura just després d'exportar el graf. El fitxer `metadata.json` també es regenera abans d’aquesta comprovació.
2. Descarrega el JAR oficial de [Maven Central](https://repo.maven.apache.org/maven2/org/gephi/gephi-toolkit/0.10.1/gephi-toolkit-0.10.1-all.jar). La versió 0.10.1 és compatible amb el Java 11 utilitzat aquí. No cal instal·lar-lo al sistema.
3. Amb Java 11 i des de `PAC2/gephi`, executa (adapta el camí del JAR):

```sh
javac -cp /tmp/gephi-toolkit-0.10.1-all.jar -d /tmp MapaGephi.java
java -Djava.awt.headless=true -Dnetbeans.user=/tmp/gephi-user-uoc -Xmx2g -cp /tmp/gephi-toolkit-0.10.1-all.jar:/tmp MapaGephi .
python3 crea_visor.py
```

4. Torna a executar la cel·la 23 per incorporar l'HTML actualitzat i les sortides. Conserva la carpeta `gephi` al costat del notebook per permetre'n la reexecució. L'HTML integrat a la sortida és autocontingut; el visor també funciona obrint `reposts_interactiu.html` directament al navegador. Jupyter pot requerir marcar el notebook com a fiable per mostrar HTML interactiu.

La disposició usa ForceAtlas2: 1.800 iteracions, pesos amb exponent 1, escala 10, gravetat 1, Barnes–Hut theta 1,2 i un fil; evita superposicions en les últimes 300 iteracions. Les posicions inicials tenen llavor 42. Els colors són els de la partició de NetworkX, sense tornar a detectar comunitats a Gephi. La mida es defineix com `2 + 18 * sqrt(strength / max_strength)` abans de l'escalat de previsualització de Gephi. S'etiqueten els 20 perfils amb més força total; tots es poden consultar amb el cursor o el cercador.

Fonts: [Gephi Toolkit](https://gephi.org/toolkit/), [exemples oficials](https://github.com/gephi/gephi-toolkit-demos), [Good et al. (2010)](https://arxiv.org/html/0910.0165v2), [Louvain a NetworkX](https://networkx.org/documentation/stable/reference/algorithms/generated/networkx.algorithms.community.louvain.louvain_communities.html). Assistència d'IA: Codex (OpenAI), per elaborar, documentar i verificar la solució.
