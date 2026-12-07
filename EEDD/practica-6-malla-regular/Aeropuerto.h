//
// Created by Raúl on 28/09/2023.
//

#ifndef EEDD_PR1B_AEROPUERTO_H
#define EEDD_PR1B_AEROPUERTO_H
#include <string>
#include "UTM.h"
class Aeropuerto {
private:
    std::string id;
    std::string iata;
    std::string tipo;
    std::string nombre;
    UTM posicion;
    std::string continente;
    std::string iso_pais;
public:
Aeropuerto();
Aeropuerto(const Aeropuerto &objorig);
Aeropuerto(const std::string &i,const std::string &ide,const std::string &ti,const std::string &nom,const UTM &posicion,const std::string &cont,const std::string &ipais);
std::string getId() const;
std::string getIata() const;
std::string getTipo() const;
std::string getNombre() const;
UTM getPosicion() const;
std::string getContinente() const;
std::string getIsopais() const;
Aeropuerto& setId(std::string _id);
Aeropuerto& setIata(std::string _iata);
bool operator<(const Aeropuerto &a) const;
bool operator==(const Aeropuerto &a) const;
Aeropuerto &operator=(const Aeropuerto &aero);
float getX();
float getY();
};


#endif //EEDD_PR1B_AEROPUERTO_H
