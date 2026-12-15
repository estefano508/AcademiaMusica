"""Prueba sobre la semilla original. Requiere requests."""
import requests
import xml.etree.ElementTree as ET
from os import getenv

base = getenv('URL', 'http://localhost:8080')
api = '/api/v1/'
ruta = api + 'inscripciones'
soap = '/soap/inscripciones'
sesion = requests.Session()
sesion.headers['X-Restaurante-Request'] = '1'

def comprobar(metodo, recurso, estado, datos=None, **args):
    r = sesion.request(metodo, base + recurso, json=datos, timeout=30, **args)
    print(metodo, recurso, r.status_code, flush=True)
    assert r.status_code == estado, r.text[:500]
    return r

def login(nombre, clave):
    comprobar('POST',api+'auth/login',200,dict(username=nombre,password=clave))

for recurso in [ruta,api+'cursos',soap+'?wsdl']:
    comprobar('GET',recurso,401)
login('admin','ClaveAdmin26!')
assert len(comprobar('GET',api+'cursos',200).json()) >= 5
lista = comprobar('GET',ruta,200).json()
assert any(i['cursoNombre'] for i in lista)
comprobar('GET',ruta+'/0',404)
datos = dict(codigo='INS-9876',estudianteNombre='Prueba temporal',cedula='0000000001',
             fechaInscripcion='2026-12-15',valor=0,estado='ACTIVA',cursoId=2)
assert 'cedula' in comprobar('POST',ruta,400,dict(datos,cedula='ABC')).json()['campos']
comprobar('POST',ruta,409,dict(datos,cursoId=1))
comprobar('POST',ruta,409,dict(datos,codigo='INS-0001'))
creada = comprobar('POST',ruta,201,datos)
url = ruta+'/'+str(creada.json()['id'])
assert creada.headers['Location'].endswith(url)
try:
    comprobar('GET',url,200)
    comprobar('PUT',url,409,dict(datos,cursoId=1))
    comprobar('PUT',url,200,dict(datos,cursoId=1,estado='RETIRADA'))
    login('secretaria','ClaveMusic26!')
    comprobar('DELETE',url,403)
    assert ET.fromstring(comprobar('GET',soap+'?wsdl',200).content).tag.endswith('definitions')
    xml = """<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:a="urn:academia">
 <soapenv:Body><a:consultarInscripcionPorCodigo><a:codigo>INS-0001</a:codigo></a:consultarInscripcionPorCodigo></soapenv:Body>
</soapenv:Envelope>"""
    for codigo,estado in [('INS-0001',200),('INS-9999',500)]:
        respuesta = comprobar('POST',soap,estado,data=xml.replace('INS-0001',codigo),
                              headers={'Content-Type':'text/xml','SOAPAction':'"urn:consulta"'})
        print(respuesta.text[:600])
        assert (codigo if estado==200 else 'Fault') in respuesta.text
finally:
    login('admin','ClaveAdmin26!')
    comprobar('DELETE',url,204)
    comprobar('GET',url,404)
