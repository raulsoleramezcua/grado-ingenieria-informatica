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
    std::string ident;
    std::string tipo;
    std::string nombre;
    UTM posicion;
    std::string continente;
    std::string iso_pais;
public:
Aeropuerto();
Aeropuerto(const Aeropuerto &objorig);
Aeropuerto(const std::string &i,const std::string &ide,const std::string &ti,const std::string &nom,const float &lat,const float &longi,const std::string &cont,const std::string &ipais);
std::string getId() const;
std::string getIdent() const;
std::string getTipo() const;
std::string getNombre() const;
UTM getPosicion() const;
std::string getContinente() const;
std::string getIsopais() const;
Aeropuerto& setId(std::string _id);
bool operator<(const Aeropuerto &a) const;
bool operator==(const Aeropuerto &a) const;
};


#endif //EEDD_PR1B_AEROPUERTO_H
