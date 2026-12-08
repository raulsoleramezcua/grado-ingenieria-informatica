//
// Created by Raúl on 04/03/2023.
//

#ifndef PRACTICA_3_TEMAZO_H
#define PRACTICA_3_TEMAZO_H

#include<iostream>
#include "Fecha.h"
class Temazo {
private:
    std::string titulo="NoTitulo";
    std::string interprete="NoInterprete";
    int duracion=0;
    int puntuacion=0;
    std::string nombreUltimoGarito="NoNombre";
    Fecha fechaUltimoUso=Fecha();

public:
    Temazo();
    Temazo(const Temazo &orig);
    Temazo(const std::string &ttitulo,const std::string &iinterprete,const int &dduracion,const std::string &nnombreUltimoGarito,const Fecha &ffechaUltimoUso,int ppuntuacion);
    void setTitulo(const std::string &ttitulo);
    std::string getTitulo() const;
    void setInterprete(const std::string &iinterprete);
    std::string getInterprete() const ;
    void setDuracion(const int &dduracion);
    int getDuracion() const;
    int getPuntuacion() const;
    void setnombreUltimoGarito(const std::string &nnombreUltimoGarito);
    std::string getNombreUltimoGarito() const;
    void setfechaUltimoUso(const Fecha &ffechaUltimoUso);
    Fecha getfechaUltimoUso() const;
    virtual ~Temazo();

};



#endif //PRACTICA_3_TEMAZO_H
