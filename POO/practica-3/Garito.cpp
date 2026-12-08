//
// Created by Raúl on 04/03/2023.
//

#include "Garito.h"
#include "ParametroNoValido.h"
Garito::Garito():nombre(""),direccion("") {}
Garito::Garito(const Garito &orig) {
    nombre=orig.nombre;
    direccion=orig.direccion;
}
Garito::Garito(std::string nnombre, std::string ddireccion):
        nombre(nnombre),
        direccion(ddireccion)
{}
void Garito::setNombre(const std::string &nnombre) {
    if(nnombre==""){
        throw ParametroNoValido(" [Garito.h]: setNombre:"," La cadena es Incorrecta");
    }
    nombre=nnombre;
}
std::string Garito::getNombre() const {
    return nombre;
}
void Garito::setDireccion(const std::string &ddireccion) {
    if (ddireccion=="")
        throw ParametroNoValido(" [Garito.h]: setDireccion:"," La cadena es Incorrecta");
    direccion=ddireccion;
    direccion=ddireccion;
}
std::string Garito::getDireccion() const {
    return direccion;
}
Garito::~Garito() {

}