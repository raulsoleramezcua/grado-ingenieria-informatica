//
// Created by Raúl on 04/03/2023.
//

#ifndef PRACTICA_3_PARAMETRONOVALIDO_H
#define PRACTICA_3_PARAMETRONOVALIDO_H

#include<iostream>
class ParametroNoValido {
public:
    ParametroNoValido()=default;
    ParametroNoValido(const std::string &origen, const std::string &descrip);
    ParametroNoValido(const ParametroNoValido& orig);
    virtual ~ParametroNoValido();

    std::string queOcurre() const;

private:
    std::string origen="";
    std::string descripcion="";
};



#endif //PRACTICA_3_PARAMETRONOVALIDO_H
