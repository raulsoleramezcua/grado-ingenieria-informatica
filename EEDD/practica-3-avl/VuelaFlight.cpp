//
// Created by admin on 17/10/2023.
//

using namespace std;
#include "VuelaFlight.h"

/**
 * @brief constructor por defecto de la clase VuelfaFlight
 * @post también inicializa la lista de rutas y el vector dinámico de aeropuertos
 */
VuelaFlight::VuelaFlight():rutas(),aeropuertos(),work() {

}
/**
 * @brief buscarRutaOriDes,busca una ruta con dos aeropuertos uno como origen y otro como destino
 * @param[in] idAeOrig
 * @param[in] idAeDest
 * @return ite.dato que es la ruta que tiene como origen y destino esos aeropuertos
 */
Ruta &VuelaFlight::buscarRutaOriDes(std::string idAeOrig, std::string idAeDest) {
    ListaEnlazada<Ruta>::Iterador ite=rutas.iterador();
    while(!ite.fin()){
        if(ite.dato().getOrigen()->getIata()==idAeOrig && ite.dato().getDestino()->getIata()==idAeDest){
            return ite.dato();
        }
        ite.siguiente();
    }
    throw std::invalid_argument("No existe ruta entre estos aeropuertos");
}
/**
 * @brief buscarAeropuertoPais
 * @post crea un vector dinámico y busca los aeropuertos por el pais introducido por la cabecera añadiendolos a dicho vector si es encontrado
 * @param[in] pais
 * @return vc que es un vector dinámico cuyos aeropuertos tienen el mismo pais que se le pasa por cabecera
 */
VDinamico<Aeropuerto *> VuelaFlight::buscarAeropuertoPais(std::string pais) {
    VDinamico<Aeropuerto*> vc;
    for (int i = 0; i < aeropuertos.tamlog(); i++) {
        if (aeropuertos[i].getIsopais() == pais) {
            vc.inserta(&(aeropuertos[i]));
        }
    }
    return vc;
}
/**
 * @brief addNuevoAeropuerto
 * @post inserta un nuevo aeropuerto en el vector dinámico de aeropuertos con los valores que se pasan por la cabecera
 * @param[in] i
 * @param[in] ide
 * @param[in] ti
 * @param[in] nom
 * @param[in] pos
 * @param[in] cont
 * @param[in] ipais
 */
void VuelaFlight::addNuevoAeropuerto(const std::string &i, const std::string &ide, const std::string &ti,
                                     const std::string &nom, const UTM &pos,
                                     const std::string &cont, const std::string &ipais) {
    Aeropuerto aero(i, ide, ti, nom,pos, cont, ipais);
    aeropuertos.inserta(aero);
}
/**
 * @brief Destructor de la clase VuelaFlight
 */
VuelaFlight::~VuelaFlight() {}
/**
 * @brief buscarRutaOrigen
 * @post crea una lista con todas las rutas que tengan el origen que se le pasa por cabecera
 * @param[in] idAeOrig
 * @return li,lista con todas las rutas que tengan ese origen
 */
ListaEnlazada<Ruta *> VuelaFlight::buscarRutaOrigen(std::string idAeOrig) {
    ListaEnlazada<Ruta*> li;
    ListaEnlazada<Ruta>::Iterador ite=rutas.iterador();

    while(!ite.fin()){
        if(ite.dato().getOrigen()->getIata()==idAeOrig){
            li.insertaFin(&(ite.dato()));
        }
        ite.siguiente();
    }
    return li;
}
/**
 * @brief addNuevaRuta
 * @post añade una nueva ruta a la nueva lista de rutas con los parametros de la cabecera
 * @param[in] idAeOrig
 * @param[in] idAeDest
 * @param[in] aero
 */
void VuelaFlight::addNuevaRuta(std::string idAeOrig, std::string idAeDest, std::string idAeroli) {
    Aeropuerto aer1;
    aer1.setIata(idAeOrig);
    int pos=aeropuertos.busquedaOrd(aer1);
    if(pos==-1){
        throw std::invalid_argument("Aeropuerto de origen no existente");
    }
    Aeropuerto aer2;
    aer2.setIata(idAeDest);
    int pos2=aeropuertos.busquedaOrd(aer2);
    if(pos2==-1){
        throw std::invalid_argument("Aeropuerto de destino no existente");
    }
    Aeropuerto *origen = &aeropuertos[pos];
    Aeropuerto *destino = &aeropuertos[pos2];

    Aerolinea aeroli;
    aeroli.setIcao(idAeroli);
    Aerolinea *paeroli;
    paeroli=work.buscaRecur(aeroli);
    if(!paeroli){
        throw std::invalid_argument("Compania no existente");
    }
        rutas.insertaFin(Ruta(paeroli,origen,destino));
        paeroli->linkAerolRuta(&rutas.fin());

}
/**
 * @brief ordenaAeropuertos
 * @post función que llama al ordenar del vector dinámico para ordenar los aeropuertos de menor a mayor
 */
void VuelaFlight::ordenaAeropuertos(){
    aeropuertos.ord();
}

Aerolinea *VuelaFlight::buscaAerolinea(const std::string &icaoAeroli) {
    Aerolinea aeroli;
    aeroli.setIcao(icaoAeroli);
    Aerolinea *paeroli=work.buscaRecur(aeroli);
    if(paeroli){
        return paeroli;
    }else{
        throw std::invalid_argument("La aerolínea no existe");
    }
}
/**
 * @brief buscaAerolineasActivas
 * @post busca las aerolíneas activas y las almacena en un vector dinámico
 * @return toRet, que es un vector dinámico de punteros a Aerolínea
 */
VDinamico<Aerolinea *> VuelaFlight::buscaAerolineasActivas() {
    VDinamico<Aerolinea*> va;
    VDinamico<Aerolinea*> toRet;
    va=work.recorreInorden();
    for(int i=0;i<va.tamlog();i++){
        if(va[i]->getActivo()==true){
            toRet.inserta(va[i]);
        }
    }
    return toRet;
}
/**
 * @brief addNuevaAerolinea
 * @post añade una nueva aerolínea a la estructura work de VuelaFlight
 * @param[in] id
 * @param[in] icao
 * @param[in] nombre
 * @param[in] pais
 * @param[in] activo
 */
void VuelaFlight::addNuevaAerolinea(unsigned int id, const std::string &icao, const std::string &nombre,
                                    const std::string &pais, const bool &activo) {
    Aerolinea aeroli(id,icao,nombre,pais,activo);
    work.inserta(aeroli);
}