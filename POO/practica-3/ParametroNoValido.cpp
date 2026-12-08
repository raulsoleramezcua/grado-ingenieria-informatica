//
// Created by Raúl on 04/03/2023.
//

#include "ParametroNoValido.h"
ParametroNoValido::ParametroNoValido(const std::string &origen, const std::string &descrip):
        origen(origen), descripcion(descrip){
}

ParametroNoValido::ParametroNoValido(const ParametroNoValido& orig):
        origen(orig.origen), descripcion(orig.descripcion){
}

ParametroNoValido::~ParametroNoValido() {
}

std::string ParametroNoValido::queOcurre() const{
    return "["+origen+"]:"+descripcion;
}