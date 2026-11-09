"""Integra l'SVG exportat per Gephi en un visor local sense dependències."""
import hashlib
import json
from pathlib import Path
import xml.etree.ElementTree as ET

folder = Path(__file__).resolve().parent
metadata = json.loads((folder / 'metadata.json').read_text())
namespace = 'http://www.w3.org/2000/svg'
ET.register_namespace('', namespace)
root = ET.parse(folder / 'reposts_gephi.svg').getroot()
circles = root.findall(f'.//{{{namespace}}}circle')
assert len(circles) == len(metadata['nodes'])
for circle in circles:
    node_id = circle.attrib['class'].removeprefix('id_')
    data = metadata['nodes'][node_id]
    circle.set('data-id', node_id)
    title = ET.SubElement(circle, f'{{{namespace}}}title')
    title.text = (f"{data['handle']} · C{data['community']} · "
                  f"Força total: {data['strength']}")
svg = ET.tostring(root, encoding='unicode')
# Escapem < per impedir que una cadena de dades tanqui l'script HTML.
payload = json.dumps(metadata, ensure_ascii=False).replace('<', '\\u003c')
viewer = (folder / 'visor_template.html').read_text().replace('__SVG__', svg).replace('__METADATA__', payload)
(folder / 'reposts_interactiu.html').write_text(viewer)
manifest = {'signature': metadata['signature'], 'gephi_toolkit': '0.10.1',
            'layout': 'ForceAtlas2', 'iterations': 1800, 'threads': 1,
            'initial_position_seed': 42, 'nodes': len(circles), 'edges': metadata['edges'],
            'svg_sha256': hashlib.sha256((folder / 'reposts_gephi.svg').read_bytes()).hexdigest()}
(folder / 'manifest.json').write_text(json.dumps(manifest, indent=2))
print(f"Visor generat: {len(circles)} nodes, SVG vectorial i dades locals.")
