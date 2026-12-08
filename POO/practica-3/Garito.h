//
// Created by Raúl on 04/03/2023.
//

#ifndef PRACTICA_3_GARITO_H
#define PRACTICA_3_GARITO_H

#include<iostream>
class Garito {
private:
    std::string nombre="";
    std::string direccion="";
public:
    Garito();
    Garito(const Garito &orig);
    Garito(std::string nnombre,std::string ddireccion);
    void setNombre(const std::string &nnombre);
    std::string getNombre() const;
    void setDireccion(const std::string &ddireccion);
    std::string getDireccion() const;
    virtual ~Garito();
};


#endif //PRACTICA_3_GARITO_H
