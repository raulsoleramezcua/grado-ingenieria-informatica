//
// Created by Raúl on 11/11/2023.
//

#ifndef EEDD_PR1B_VUELO_H
#define EEDD_PR1B_VUELO_H
class Aerolinea;
#include <string>
#include "Fecha.h"
#include "Aeropuerto.h"
class Vuelo {
private:
    std::string NumVuelo;
    std::string Avion;
    std::string datoMeteo;
    Fecha fecha;
    Aeropuerto *airpOrigen;
    Aeropuerto *airpDestino;
    Aerolinea *linkAeroli;
public:
    Vuelo();
    Vuelo(const Vuelo &orig);
    Vuelo(const std::string &_numVuelo,const std::string &_avion,const std::string &_datoMeteo,const Fecha &_fecha,Aeropuerto *_airpOrigen,Aeropuerto *_airpDestino,Aerolinea *_linkAeroli);
    Aerolinea *getAerolinea()const;
    Aeropuerto *getAeropuertoOrig()const ;
    Aeropuerto *getAeropuertoDest()const;
    std::string getNumVuelo()const;
    std::string getAvion()const;
    std::string getdatoMeteo()const;
    Fecha getFecha()const;
};


#endif //EEDD_PR1B_VUELO_H
