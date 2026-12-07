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
class VuelaFlight {
private:
    std::list<Ruta> rutas;
    std::vector<Aeropuerto> aeropuertos;
    std::map<std::string,Aerolinea> work;
public:
    VuelaFlight();
    Ruta &buscarRutaOriDes(std::string idAeOrig,std::string idAeDest);
    std::list<Ruta*> buscarRutaOrigen(std::string idAeOrig);
    std::vector<Aeropuerto*> buscarAeropuertoPais(std::string pais);
    void addNuevaRuta(std::string idAeOrig,std::string idAeDest,std::string IdAeroli);
    void addNuevoAeropuerto(const std::string &i, const std::string &ide, const std::string &ti, const std::string &nom,
                            const UTM &pos,const std::string &cont, const std::string &ipais);
    ~VuelaFlight();
    void ordenaAeropuertos();
    Aerolinea *buscaAerolinea(const std::string &icaoAeroli);
    std::vector<Aerolinea*> buscaAerolineasActivas();
    void addNuevaAerolinea(unsigned int id,const std::string &icao,const std::string &nombre,const std::string &pais,const bool &activo);
    bool registrarVuelos(std::string &nvue,std::string &origen,std::string &destino,std::string &avion,std::string &clima,Fecha fecha);
    void cargarVuelos(const std::string &fichVuelos);
    std::vector<Vuelo*> buscaVuelos(const std::string &numvuelo);
    std::vector<Vuelo*> vuelosOperadosPor(const std::string &icaoAeroli,Fecha f);
    std::set<std::string> buscaVuelosDestAerop(const std::string &paisOrig,const std::string &Iata);
};


#endif //EEDD_PR1B_VUELAFLIGHT_H
