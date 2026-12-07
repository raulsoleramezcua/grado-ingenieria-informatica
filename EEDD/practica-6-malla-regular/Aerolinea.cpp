//
// Created by admin on 24/10/2023.
//

#include "Aerolinea.h"
#include "Ruta.h"
/**
 * @brief constructor por defecto de la clase aerolinea
 */
Aerolinea::Aerolinea():id(0),icao(""),nombre(""),pais(""),activo(false),aerorutas() {

}
/**
 * @brief constructor copia de la clase aerolinea
 * @param[in] aeroli que es el objeto a partir del cual se crea el nuevo
 */
Aerolinea::Aerolinea(const Aerolinea &aeroli):id(aeroli.id),icao(aeroli.icao),nombre(aeroli.nombre),pais(aeroli.pais),
                    activo(aeroli.activo),aerorutas()
{

}
/**
 * @brief constructor parametrizado de la clase aerolinea
 * @param[in] id
 * @param[in] icao
 * @param[in] nombre
 * @param[in] pais
 * @param[in] activo
 */
Aerolinea::Aerolinea(unsigned int id, const std::string &icao, const std::string &nombre, const std::string &pais,
                     bool activo):id(id),icao(icao),nombre(nombre),pais(pais),activo(activo),aerorutas() {

}
/**
 * @brief getId
 * @post devuelve el valor del atributo id
 * @return id
 */
unsigned int Aerolinea::getId() const {
    return id;
}
/**
 * @brief setId
 * @post asigna un valor al atributo id
 * @param[in] _id que es el valor que se va a asignar a id
 */
void Aerolinea::setId(unsigned int &_id) {
    id=_id;
}
/**
 * @brief getNombre
 * @post devuelve el valor del atributo nombre
 * @return nombre
 */
std::string Aerolinea::getNombre() const {
    return nombre;
}
/**
 * @brief setNombre
 * @post asigna un valor al atributo nombre
 * @param[in] _nombre que es el valor que se va a asignar a nombre
 */
void Aerolinea::setNombre(const std::string &_nombre) {
    nombre=_nombre;
}
/**
 * @brief getPais
 * @post devuelve el valor del atributo pais
 * @return pais
 */
std::string Aerolinea::getPais() const {
    return pais;
}
/**
 * @brief setPais
 * @post asigna un valor al atributo pais
 * @param[in] _pais que es el valor que se va a asignar a pais
 */
void Aerolinea::setPais(const std::string &_pais) {
    pais=_pais;
}
/**
 * @brief getActivo
 * @post devuelve el valor del atributo activo
 * @return activo
 */
bool Aerolinea::getActivo() const {
    return activo;
}
/**
 * @brief setActivo
 * @post asigna un valor al atributo activo
 * @param[in] _activo
 */
void Aerolinea::setActivo(const bool &_activo) {
    activo=_activo;
}
/**
 * @brief getIcao
 * @post devuelve el valor del atributo icao
 * @return icao
 */
std::string Aerolinea::getIcao() const {
    return icao;
}
/**
 * setIcao
 * @post asigna un valor al atributo activo
 * @param[in] _icao
 */
void Aerolinea::setIcao(const std::string &_icao) {
    icao=_icao;
}
/**
 * @brief operator< de la clase aerolinea
 * @post compara cual de las dos aerolineas es menor según su icao
 * @param[in] aerolinea
 * @return true si aerolinea.icao es menor que icao o false en caso contrario
 */
bool Aerolinea::operator<(const Aerolinea &aerolinea) const {
    return icao<aerolinea.icao;
}
/**
 * @brief getAeropuertosOrig
 * @post devuelve un vector de punteros a aeropuerto de todos los aeropuertosID de origen que funcionan en la aerolínea
 * @return vaero,que es un vector dinámico de punteros a aeropuerto
 */
std::vector<Aeropuerto*>Aerolinea::getAeropuertosOrig() {

    std::vector<Aeropuerto*> vaero;
    std::map<std::string,Aeropuerto*> av;
    std::map<std::string,Aeropuerto*>::iterator ite;
    std::deque<Ruta*>::iterator ite2=aerorutas.begin();
    for(;ite2!=aerorutas.end();ite2++){
       Aeropuerto *p=(*ite2)->getOrigen();
       ite=av.find(p->getIata());
       if(ite==av.end()){
           vaero.push_back(p);
           std::pair<std::string,Aeropuerto*> par(p->getIata(),p);
           av.insert(par);
       }
    }
    return vaero;

}

/**
 * @brief getRutasdeAeropuerto
 * @post devuelve un vector dinámico de punteros a rutas cuyo aeropuerto de origen o destino tengan el mismo iata que el que se pasa por cabecera
 * @param[in] _iata el iata a buscar
 * @return vruta que es un vector dinámico de punteros a ruta
 */
std::vector<Ruta *> Aerolinea::getRutasdeAeropuerto(const std::string &_iata) {
    std::vector<Ruta *> vruta;
    std::deque<Ruta*>::iterator ite = aerorutas.begin();
    for(;ite!=aerorutas.end();ite++){
        if((*ite)->getOrigen()->getIata()==_iata||(*ite)->getDestino()->getIata()==_iata){
            vruta.push_back(*ite);
        }
    }
    return vruta;
}
/**
 * @brief linkAerolRuta
 * @post enlaza la aerolinea con ruta
 * @param[in] r puntero a ruta
 */
void Aerolinea::linkAerolRuta(Ruta *r) {
    aerorutas.push_back(r);
}
/**
 * @brief getTam
 * @post devuelve el tamaño de la estructura aerorutas
 * @return aerorutas.tam que es el tamaño de la estructura aerorutas
 */
int Aerolinea::getTam() {
    return aerorutas.size();
}
/**
 * @brief Destructor de la clase Aerolínea
 */
Aerolinea::~Aerolinea() {}
/**
 * @brief addVuelo
 * @post método que añade un vuelo,si el aeropuerto de origen,destino y la aerolínea coinciden entonces llama a addVuelo en ruta
 * @param[in] v
 * @return nueVuelo,que es un puntero de tipo aerolínea
 */
Vuelo *Aerolinea::addVuelo(Vuelo &v) {
    if(!v.getAeropuertoOrig()||!v.getAeropuertoDest()||v.getAerolinea()->getIcao()!=this->getIcao()){
        return nullptr;
    }
    std::pair<std::string,Vuelo> pa(v.getNumVuelo(),v);
    Vuelos.insert(pa);
    std::multimap<std::string,Vuelo>::iterator ite=Vuelos.find(v.getNumVuelo());
    Vuelo* nueVuelo;
    if(ite!=Vuelos.end()) {
        nueVuelo = &(ite->second);
    }
    std::deque<Ruta*>::iterator ite2=aerorutas.begin();
    while(ite2!=aerorutas.end()){
        if((*ite2)->getOrigen()->getIata()==v.getAeropuertoOrig()->getIata()&&
                (*ite2)->getDestino()->getIata()==v.getAeropuertoOrig()->getIata()&&
                (*ite2)->getAerolinea()->getIcao()==v.getAerolinea()->getIcao()){
            (*ite2)->addVuelo(*nueVuelo);
        }
        ite2++;
    }
    return nueVuelo;
}
/**
 * @brief getVuelos
 * @post método que devuelve todos los métodos cuyo número de vuelo sea el mismo que el que se le pasa por cabecera
 * @param[in] numv
 * @return toRet,que es un vector de punteros a vuelo
 */
std::vector<Vuelo*> Aerolinea::getVuelos(std::string numv) {
    std::vector<Vuelo*> toRet;
    std::multimap<std::string,Vuelo>::iterator ite=Vuelos.find(numv);
    while(ite!=Vuelos.end()){
        if(ite->first==numv){
            toRet.push_back (&ite->second);
        }
        ite++;
    }
    return toRet;
}
/**
 * @brief getVuelos
 * @post método que devuelve todos los vuelos entre las dos fechas que se le pasan por cabecera
 * @param[in] ini
 * @param[in] fin
 * @return vvuelo,que es un vector de punteros a vuelo
 */
std::vector<Vuelo *> Aerolinea::getVuelos(Fecha ini, Fecha fin) {
    std::vector<Vuelo*> vvuelo;
    std::multimap<std::string,Vuelo>::iterator ite=Vuelos.begin();
    while(ite!=Vuelos.end()){
        //si niego < quiere decir que es >=
        if(!(ite->second.getFecha()<ini)&&(ite->second.getFecha()<fin||ite->second.getFecha().mismoDia(fin))){
            vvuelo.push_back (&ite->second);
        }
        ite++;
    }
    return vvuelo;
}
/**
 * @brief bajaAeropuerto
 * @param[in] iata
 * @post Borra las relaciones de el aeropuerto cuyo iata coindice con el que se pasa por la cabecera
 */
void Aerolinea::bajaAeropuerto(const std::string &iata) {
    std::multimap<std::string,Vuelo>::iterator ite;
    ite=Vuelos.begin();
    std::deque<Ruta*>::iterator ite2;
    ite2=aerorutas.begin();
    while(ite!=Vuelos.end()){
        if(ite->second.getAeropuertoOrig()->getIata()==iata||ite->second.getAeropuertoDest()->getIata()==iata){
            Vuelos.erase(ite);
        }
        ite++;
    }
    while(ite2!=aerorutas.end()){
        if((*ite2)->getOrigen()->getIata()==iata||(*ite2)->getDestino()->getIata()==iata){
            aerorutas.erase(ite2);
        }
        ite2++;
    }
}