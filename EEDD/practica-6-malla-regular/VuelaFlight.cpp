//
// Created by admin on 17/10/2023.
//

using namespace std;
#include "VuelaFlight.h"
#include <algorithm>
#include <sstream>
#include <fstream>
/**
 * @brief constructor por defecto de la clase VuelfaFlight
 * @post también inicializa la lista de rutas y el vector dinámico de aeropuertosID
 */
VuelaFlight::VuelaFlight(): rutasOrig(), rutasDest(), aeropuertosID(), work(), aeropuertosUTM() {

}
VuelaFlight::VuelaFlight(VuelaFlight &orig): rutasOrig(orig.rutasOrig), rutasDest(orig.rutasDest), aeropuertosID(orig.aeropuertosID), work(orig.work) {

}
/**
 * @brief buscarRutaOriDes,busca una ruta con dos aeropuertosID uno como origen y otro como destino
 * @param[in] idAeOrig
 * @param[in] idAeDest
 * @return ite.dato que es la ruta que tiene como origen y destino esos aeropuertosID
 */
Ruta &VuelaFlight::buscarRutaOriDes(std::string iataAeOrig, std::string iataAeDest) {
    std::multimap<std::string,Ruta>::iterator ite;
    ite=rutasOrig.find(iataAeOrig);
    while(ite!=rutasOrig.end()&&ite->first==iataAeOrig){
        if(ite->second.getDestino()->getIata()==iataAeDest){
            return ite->second;
        }
        ite++;
    }
    throw std::invalid_argument("No existe ruta entre estos aeropuertosID");
}
/**
 * @brief buscarAeropuertoPais
 * @post crea un vector dinámico y busca los aeropuertosID por el pais introducido por la cabecera añadiendolos a dicho vector si es encontrado
 * @param[in] pais
 * @return mat que es un vector dinámico cuyos aeropuertosID tienen el mismo pais que se le pasa por cabecera
 */
std::vector<Aeropuerto *> VuelaFlight::buscarAeropuertoPais(std::string pais) {
    std::vector<Aeropuerto*> vc;
    std::unordered_map<std::string ,Aeropuerto>::iterator ite;
    ite=aeropuertosID.begin();
    while(ite!=aeropuertosID.end()){
        if((*ite).second.getIsopais()==pais){
            vc.push_back(&ite->second);
        }
        ite++;
    }
    return vc;
}
/**
 * @brief addNuevoAeropuerto
 * @post inserta un nuevo aeropuerto en el vector dinámico de aeropuertosID con los valores que se pasan por la cabecera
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
    std::pair<std::string,Aeropuerto> p(ide,aero);
    aeropuertosID.insert(p);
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
std::list<Ruta *> VuelaFlight::buscarRutaOrigen(std::string iataAeOrig) {
    std::list<Ruta*> li;
    std::multimap<std::string,Ruta>::iterator ite=rutasOrig.find(iataAeOrig);

    while(ite!=rutasOrig.end()&&ite->first==iataAeOrig){
        if(ite->second.getOrigen()->getIata()==iataAeOrig){
            li.push_back (&ite->second);
        }
        ite++;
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
void VuelaFlight::addNuevaRuta(std::string iataAeOrig, std::string iataAeDest, std::string idAeroli) {
    Aeropuerto* ori=buscarAeropuerto(iataAeOrig);
    Aeropuerto* dest=buscarAeropuerto(iataAeDest);
    map<string,Aerolinea>::iterator aerolinea = work.find(idAeroli);
    if (aerolinea == work.end()) {
        throw std::invalid_argument("La compañia no existe");
    }
    std::pair p(iataAeOrig,Ruta(&aerolinea->second,ori,dest));
    Ruta* r=&rutasOrig.insert(p)->second;
    std::pair p2(iataAeDest,r);
    rutasDest.insert(p2);
    aerolinea->second.linkAerolRuta(r);
}
/**
 * @brief buscaAerolinea
 * @post busca la aerolinea según su icao
 * @param[in] icaoAeroli
 * @return &ite->second que es un puntero a Aerolinea
 */
Aerolinea *VuelaFlight::buscaAerolinea(const std::string &icaoAeroli) {
    std::map<string,Aerolinea>::iterator ite=work.begin();
    ite=work.find(icaoAeroli);
    if(ite!=work.end()){
        return &ite->second;
    }else{
        throw std::invalid_argument("La aerolínea no existe");
    }
}
/**
 * @brief buscaAerolineasActivas
 * @post busca las aerolíneas activas y las almacena en un vector dinámico
 * @return toRet, que es un vector dinámico de punteros a Aerolínea
 */
std::vector<Aerolinea *> VuelaFlight::buscaAerolineasActivas() {
    std::vector<Aerolinea*> toRet;
    std::map<string,Aerolinea>::iterator ite=work.begin();
    while(ite!=work.end()){
        if(ite->second.getActivo()){
           toRet.push_back(&ite->second);
        }
        ite++;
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
    std::pair<string,Aerolinea> paeroli(icao,aeroli);
    work.insert(paeroli).second;
}
/**
 * @brief cargarVuelos
 * @post método para cargar los vuelos en su respectiva estructura,llamando a registrarVuelos
 * @param[in] fichVuelos,es el nombre del fichero de donde se cargan los vuelos
 */
void VuelaFlight::cargarVuelos(const std::string &fichVuelos) {
    cout<<"Cargando vuelos..."<<endl;
    std::ifstream is;
    std::stringstream columnas;
    std::string fila;
    std::string nvuelo = "";
    std::string origen = "";
    std::string destino = "";
    std::string avion="";
    std::string clima="";
    std::string f="";
    int dia,mes,a;
    int c=0;

    is.open(fichVuelos); //carpeta de proyecto
    if (is.good()) {

        //Descarto la primera línea
        getline(is,fila);
        while (getline(is, fila)) {

            //¿Se ha leído una nueva fila?
            if (fila != "") {

                columnas.str(fila);

                //formato de fila: id;iata;tipo;nombre;latitud;longitud;continente;iso_pais

                getline(columnas, nvuelo, ';'); //leemos caracteres hasta encontrar y omitir ';'
                getline(columnas, origen, ';');
                getline(columnas, destino, ';');
                getline(columnas,avion, ';');
                getline(columnas,clima, ';');
                getline(columnas,f, ';');
                dia=std::stoi(f.substr(0,2));
                mes=std::stoi(f.substr(3,2));
                a=std::stoi(f.substr(6,2));
                Fecha fecha(dia,mes,a);
                fila = "";
                columnas.clear();
                this->registrarVuelos(nvuelo,origen,destino,avion,clima,fecha);
                c++;
            }
        }

        is.close();

        cout<<"Se han cargado "<<c<< " vuelos"<<endl;
    } else {
        std::cout << "Error de apertura en archivo" << std::endl;
    }
}
/**
 * @brief resgistrarVuelos
 * @post método para añadir los vuelos a su respectiva estructura,enlazandolos con su aerolínea y si este esta en una ruta lo introduce en RutasVuelo
 * @param[in] nvue
 * @param[in] origen
 * @param[in] destino
 * @param[in] avion
 * @param[in] clima
 * @param[in] fecha
 * @return  true,si los datos son correctos y puede introducirse el vuelo,false si los datos no son válidos,por lo que no puede introducirse
 */
bool VuelaFlight::registrarVuelos(std::string &nvue, std::string &origen, std::string &destino, std::string &avion,
                                  std::string &clima,Fecha fecha) {
    std::string icao=nvue.substr(0,3);
    std::map<std::string,Aerolinea>::iterator ite;
    ite=work.find(icao);
    if(ite==work.end()){
        return false;
    }
    else{
        Aeropuerto *orig;
        orig= buscarAeropuerto(origen);
        if(!orig){
            return false;
        }
        Aeropuerto *Dest;
        Dest= buscarAeropuerto(destino);
        if(!Dest){
            return false;
        }
        Vuelo v(nvue,avion,clima,fecha,orig,Dest,&ite->second);
        ite->second.addVuelo(v);
        return true;
    }
}
/**
 * @brief buscaVuelos
 * @post busca los vuelos cuyo numero de vuelo sea el mismo que se le pasa por la cabecera
 * @param[in] numvuelo
 * @return toRet, que es un vector de punteros a vuelo
 */
std::vector<Vuelo *> VuelaFlight::buscaVuelos(const std::string &numvuelo) {
    std::vector<Vuelo*> toRet;
    std::string icaoaer=numvuelo.substr(0,3);
    std::map<std::string,Aerolinea>::iterator ite=work.find(icaoaer);
    if(ite!=work.end()){
        toRet=ite->second.getVuelos(numvuelo);
    }else{
        throw std::invalid_argument("No existe ese vuelo");
    }
    return toRet;
}
/**
 * @brief vuelosOperadosPor
 * @post método que devuelve los vuelos operados por una aerolínea en un dia concreto
 * @param[in] icaoAeroli
 * @param[in] f
 * @return toRet,que es un vector de punteros a vuelo
 */
std::vector<Vuelo *> VuelaFlight::vuelosOperadosPor(const std::string &icaoAeroli, Fecha f) {
    std::vector<Vuelo*> toRet;
    std::map<std::string,Aerolinea>::iterator  ite=work.find(icaoAeroli);
    if(ite!=work.end()){
        toRet=ite->second.getVuelos(f,f);
    }else{
        throw std::invalid_argument("Esa aerolínea no existe");
    }
    return toRet;
}
/**
 * @brief buscaVuelosDestAerop
 * @param[in] paisOrig
 * @param[in] Iata
 * @return vunicos,que es un set con los iatas de los aeropuertosID de origen que viajan a un pais
 */
std::set<std::string> VuelaFlight::buscaVuelosDestAerop(const std::string &paisOrig, const std::string &Iata) {
    std::set<std::string> vunicos;
    std::vector<Vuelo*> vaux;
    std::multimap<std::string,Ruta>::iterator ite=rutasOrig.begin();
    while(ite!=rutasOrig.end()){
        vaux=ite->second.getVuelos();
        ite++;
    }
    std::vector<Vuelo*>::iterator ite2;
    for(ite2=vaux.begin();ite2!=vaux.end();ite2++){
        if((*ite2)->getAeropuertoOrig()->getIsopais()==paisOrig&&(*ite2)->getAeropuertoDest()->getIata()==Iata){
            vunicos.insert((*ite2)->getNumVuelo());
        }
    }
    return vunicos;
}
/**
 * @brief buscarAeropuerto
 * @param[in] iata
 * @post busca un Aeropuerto en la tabla hash
 * @return un puntero al Aeropuerto buscado
 */
Aeropuerto *VuelaFlight::buscarAeropuerto(const std::string &iata) {
    unordered_map<std::string,Aeropuerto>::iterator ite;
    ite=aeropuertosID.find(iata);
    if(ite!=aeropuertosID.end()){
        return &ite->second;
    }
    return nullptr;
}
/**
 * @brief getNumAeropuertos
 * @post obtiene el numero de Aeropuertos de la tabla hash,es decir el tamaño lógico
 * @return el tamaño lógico de la tabla hash
 */
unsigned int VuelaFlight::getNumAeropuertos() {
    return aeropuertosID.size();
}
/**
 * @brief eliminarAeropuerto
 * @post elimina un Aeropuerto con el iata que se le pasa por cabecera
 * @param[in] iata
 */
void VuelaFlight::eliminarAeropuerto(const std::string &iata) {
    std::map<std::string,Aerolinea>::iterator ite=work.begin();
    std::multimap<std::string,Ruta>::iterator ite2=rutasOrig.begin();
    std::multimap<std::string,Ruta*>::iterator ite3=rutasDest.begin();
    while(ite!=work.end()){
        ite->second.bajaAeropuerto(iata);
        ite++;
    }
    while(ite3!=rutasDest.end()){
        if(ite3->second->getOrigen()->getIata()==iata||ite3->second->getDestino()->getIata()==iata){
            rutasDest.erase(ite3);
        }
        ite3++;
    }
    while(ite2!=rutasOrig.end()){
        if(ite2->second.getOrigen()->getIata()==iata||ite2->second.getDestino()->getIata()==iata){
            rutasOrig.erase(ite2);
        }
        ite2++;
    }
    aeropuertosID.erase(iata);
}
/**
 * @brief eliminarAeropuertoInactivo
 * @post borra todos los aeropuertosID inactivos,es decir que no tengan ninguna ruta
 */
void VuelaFlight::eliminarAeropuertoInactivo() {
    std::unordered_map<std::string,Aeropuerto>::iterator ite;
    ite=aeropuertosID.begin();
    while(ite!=aeropuertosID.end()){
        std::multimap<std::string,Ruta*>::iterator ite2;
        ite2=rutasDest.find(ite->second.getIata());
        if(ite2==rutasDest.end()) {
            std::multimap<std::string, Ruta>::iterator ite3;
            ite3 = rutasOrig.find(ite->second.getIata());
            if(ite3==rutasOrig.end()&&ite2==rutasDest.end()){
                aeropuertosID.erase(ite->second.getIata());
            }
        }
        ite++;
    }
}
/**
 * @brief rellenaMalla
 * @post inserta los Aeropuertos en la malla
 */
void VuelaFlight::rellenaMalla() {
    unordered_map<std::string,Aeropuerto>::iterator ite=aeropuertosID.begin();
    while(ite!=aeropuertosID.end()){
        aeropuertosUTM.insertar(ite->second.getX(),ite->second.getY(),&(ite->second));
        ite++;
    }
}
/**
 * @brief buscarAeropuertosRadio
 * @param [in]pos
 * @param [in]radioKm
 * @return un vector de aeropuertos que se encuentran en un determinado radio
 */
std::vector<Aeropuerto*> VuelaFlight::buscarAeropuertosRadio(UTM pos, float radioKm) {
    std::vector<Aeropuerto*> toRet;
    toRet=aeropuertosUTM.buscarRadio(pos.getLongi(),pos.getLat(),radioKm);
    return toRet;
}
/**
 * @brief cargarMalla
 * @post este método sirve para redondear la latitud y longitud maximas y minimas para que no se produzcan fallos al cargar los aeropuertos en esta
 * @param [in]lonMin
 * @param [in]latMin
 * @param [in]lonMax
 * @param [in]latMax
 */
void VuelaFlight::cargarMalla(float lonMin,float latMin,float lonMax,float latMax){
    aeropuertosUTM=MallaRegular<Aeropuerto*>(floor(lonMin),floor(latMin),ceil(lonMax),ceil(latMax), 72);
}
/**
 * @brief datosMalla
 * @post método que muestra algunos datos relevantes sobre la malla
 */
void VuelaFlight::datosMalla() {
cout<<"Numero de aeropuertos introducidos en la malla: "<<aeropuertosUTM.numElementos()<<endl;
cout<<"Numero de aeropuertos en una casilla: "<<aeropuertosUTM.maxElementosPorCasilla()<<endl;
cout<<"Promedio de aeropuertos por casilla: "<<aeropuertosUTM.promedioElementosPorCasilla()<<endl;
}
