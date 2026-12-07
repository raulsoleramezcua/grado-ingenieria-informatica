//
// Created by admin on 24/10/2023.
//

#ifndef EEDD_PR1B_AEROLINEA_H
#define EEDD_PR1B_AEROLINEA_H
class Ruta;
#include <iostream>
#include <deque>
#include <vector>
#include "Aeropuerto.h"
#include <map>
#include "Vuelo.h"
class Aerolinea {
private:
    unsigned int id;
    std::string icao;
    std::string nombre;
    std::string pais;
    bool activo;
    std::deque<Ruta*> aerorutas;
    std::multimap<std::string,Vuelo> Vuelos;
public:
    Aerolinea();
    Aerolinea(const Aerolinea &aeroli);
    Aerolinea(unsigned int id,const std::string &icao,const std::string &nombre,const std::string &pais,bool activo);
    unsigned int getId() const;
    void setId(unsigned int &_id);
    std::string getIcao() const;
    void setIcao(const std::string &_icao);
    std::string getNombre() const;
    void setNombre(const std::string &_nombre);
    std::string getPais() const;
    void setPais(const std::string &_pais);
    bool getActivo() const;
    void setActivo(const bool &_activo);
    virtual ~Aerolinea();
    bool operator<(const Aerolinea &aerolinea) const;
    std::vector<Aeropuerto*> getAeropuertosOrig();
    std::vector<Ruta*> getRutasdeAeropuerto(const std::string &_iata);
    void linkAerolRuta(Ruta *r);
    int getTam();
    Vuelo *addVuelo(Vuelo &v);
    std::vector<Vuelo*>getVuelos(std::string numv);
    std::vector<Vuelo*>getVuelos(Fecha ini,Fecha fin);
    void bajaAeropuerto(const std::string &iata);
};


#endif //EEDD_PR1B_AEROLINEA_H
