from unittest import  TestCase
from requests import post

data_invalida_post = {

  "nombre": "Juan",
  "rut": "1111111-8",
  "telefono": "+56 9 2433 1184",
  "activo": True,

}

data_invalida_post_2 = {

  "nombre": "Juan",
  "rut": "",
  "telefono": "+56 9 2433 1184",
  "activo": True,

}

data_invalida_post_3 = {
  
  "nombre": "",
  "rut": "21567795-8",
  "telefono": "+56 9 2433 1184",
  "activo": True,

}

data_invalida_post_4 ={
  
  "nombre": "Eduardo",
  "rut": "21567795-8",
  "telefono": "+56 9 2433 1184",
  "activo": True,

}



class PeticionesConductores(TestCase):
  
  def test_post_invalido_rut(self):

    respuesta = post("http://localhost:5081/conductores", json=data_invalida_post)
    self.assertEqual("El rut es invalido, asegurese de enviar uno valido.", respuesta.content.decode())


  def test_post_invalido_rut_vacio(self):

    respuesta = post("http://localhost:5081/conductores", json=data_invalida_post_2)
    self.assertEqual("NO puede dejar vacio el rut del conductor.", respuesta.content.decode())


  def test_post_invalido_nombre_vacio(self):

    respuesta = post("http://localhost:5081/conductores", json=data_invalida_post_3)
    self.assertEqual("El nombre del conductor NO puede estar vacio", respuesta.content.decode())

  # esto solo se podrá ejecutar cuando ya haya algun rut registrado.
  def test_post_invalido_rut_repetido(self):

    respuesta = post("http://localhost:5081/conductores", json=data_invalida_post_4)
    self.assertEqual("Porfavor no ingrese un rut que ya ha sido ingresado.", respuesta.content.decode())