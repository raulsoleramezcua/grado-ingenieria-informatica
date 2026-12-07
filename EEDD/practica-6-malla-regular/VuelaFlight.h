//
// Created by admin on 17/10/2023.
//

#ifndef EEDD_PR1B_VUELAFLIGHT_H
#define EEDD_PR1B_VUELAFLIGHT_H
#include "Aeropuerto.h"
#include "Ruta.h"
#include <list>
#include <vector>
#include "Aerolinea.h"
#include <map>
#include <set>
#include <unordered_map>
#include "MallaRegular.h"
class VuelaFlight {
private:
    std::multimap<std::string,Ruta> rutasOrig;
    std::multimap<std::string,Ruta*> rutasDest;
    std::unordered_map<std::string,Aeropuerto> aeropuertosID;
    std::map<std::string,Aerolinea> work;
    MallaRegular<Aeropuerto*> aeropuertosUTM;
public:
    VuelaFlight();
    VuelaFlight(VuelaFlight &orig);
    Ruta &buscarRutaOriDes(std::string iataAeOrig,std::string iataAeDest);
    std::list<Ruta*> buscarRutaOrigen(std::string iataAeOrig);
    std::vector<Aeropuerto*> buscarAeropuertoPais(std::string pais);
    void addNuevaRuta(std::string iataAeOrig,std::string iataAeDest,std::string idAeroli);
    void addNuevoAeropuerto(const std::string &i, const std::string &ide, const std::string &ti, const std::string &nom,
                            const UTM &pos,const std::string &cont, const std::string &ipais);
    ~VuelaFlight();
    Aerolinea *buscaAerolinea(const std::string &icaoAeroli);
    std::vector<Aerolinea*> buscaAerolineasActivas();
    void addNuevaAerolinea(unsigned int id,const std::string &icao,const std::string &nombre,const std::string &pais,const bool &activo);
    bool registrarVuelos(std::string &nvue,std::string &origen,std::string &destino,std::string &avion,std::string &clima,Fecha fecha);
    void cargarVuelos(const std::string &fichVuelos);
    std::vector<Vuelo*> buscaVuelos(const std::string &numvuelo);
    std::vector<Vuelo*> vuelosOperadosPor(const std::string &icaoAeroli,Fecha f);
    std::set<std::string> buscaVuelosDestAerop(const std::string &paisOrig,const std::string &Iata);
    Aeropuerto *buscarAeropuerto(const std::string &iata);
    unsigned int getNumAeropuertos();
    void eliminarAeropuerto(const std::string &iata);
    void eliminarAeropuertoInactivo();
    void rellenaMalla();
    std::vector<Aeropuerto*> buscarAeropuertosRadio(UTM pos,float radioKm);
    std::vector<Aeropuerto*> aeropuertosMasSalidas(const UTM &pos,float radioKm);
    void cargarMalla(float lonMin,float latMin,float lonMax,float latMax);
    void datosMalla();
};


#endif //EEDD_PR1B_VUELAFLIGHT_H
