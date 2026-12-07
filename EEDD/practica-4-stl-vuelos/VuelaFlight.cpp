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
    std::list<Ruta>::iterator ite=rutas.begin();
    while(ite!=rutas.end()){
        if(ite->getOrigen()->getIata()==idAeOrig && ite->getDestino()->getIata()==idAeDest){
            return *ite;
        }
        ite++;
    }
    throw std::invalid_argument("No existe ruta entre estos aeropuertos");
}
/**
 * @brief buscarAeropuertoPais
 * @post crea un vector dinámico y busca los aeropuertos por el pais introducido por la cabecera añadiendolos a dicho vector si es encontrado
 * @param[in] pais
 * @return vc que es un vector dinámico cuyos aeropuertos tienen el mismo pais que se le pasa por cabecera
 */
std::vector<Aeropuerto *> VuelaFlight::buscarAeropuertoPais(std::string pais) {
    std::vector<Aeropuerto*> vc;
    for (int i = 0; i < aeropuertos.size(); i++) {
        if (aeropuertos[i].getIsopais() == pais) {
            vc.push_back(&(aeropuertos[i]));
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
    aeropuertos.push_back(aero);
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
std::list<Ruta *> VuelaFlight::buscarRutaOrigen(std::string idAeOrig) {
    std::list<Ruta*> li;
    std::list<Ruta>::iterator ite=rutas.begin();

    while(ite!=rutas.end()){
        if(ite->getOrigen()->getIata()==idAeOrig){
            li.push_back(&(*ite));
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
void VuelaFlight::addNuevaRuta(std::string idAeOrig, std::string idAeDest, std::string idAeroli) {
    std::map<string,Aerolinea>::iterator aeroli=work.find(idAeroli);
    if(aeroli==work.end()){
        throw std::invalid_argument("Compania no existente");
    }

    Aeropuerto aer1;
    aer1.setIata(idAeOrig);
    std::vector<Aeropuerto>::iterator pos=std::lower_bound(aeropuertos.begin(), aeropuertos.end(),aer1);
    if(pos!=aeropuertos.end()&&pos->getIata()!=idAeOrig){
        throw std::invalid_argument("Aeropuerto de origen no existente");
    }
    Aeropuerto aer2;
    aer2.setIata(idAeDest);
    std::vector<Aeropuerto>::iterator pos2= std::lower_bound(aeropuertos.begin(), aeropuertos.end(),aer2);
    if(pos2==aeropuertos.end()||pos2->getIata()!=idAeDest){
        throw std::invalid_argument("Aeropuerto de destino no existente");
    }
    Aeropuerto *origen = &(*pos);
    Aeropuerto *destino = &(*pos2);

        rutas.push_back(Ruta(&aeroli->second,origen,destino));
        aeroli->second.linkAerolRuta(&rutas.back());

}
/**
 * @brief ordenaAeropuertos
 * @post función que llama al ordenar del vector dinámico para ordenar los aeropuertos de menor a mayor
 */
void VuelaFlight::ordenaAeropuertos(){
    std::sort(aeropuertos.begin(), aeropuertos.end());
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
        Aeropuerto ae1;
        ae1.setIata(origen);
        std::vector<Aeropuerto>::iterator ite1=std::lower_bound(aeropuertos.begin(),aeropuertos.end(),ae1);
        if(ite1==aeropuertos.end()||ite1->getIata()!=origen){
            return false;
        }
        int pos1;
        pos1=ite1-aeropuertos.begin();
        Aeropuerto ae2;
        ae2.setIata(destino);
        std::vector<Aeropuerto>::iterator ite2=std::lower_bound(aeropuertos.begin(),aeropuertos.end(),ae2);
        if(ite2==aeropuertos.end()||ite2->getIata()!=destino){
            return false;
        }
        int pos2;
        pos2=ite2-aeropuertos.begin();
        Aeropuerto *orig=&aeropuertos[pos1];
        Aeropuerto *dest=&aeropuertos[pos2];

        Vuelo v(nvue,avion,clima,fecha,orig,dest,&ite->second);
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

std::set<std::string> VuelaFlight::buscaVuelosDestAerop(const std::string &paisOrig, const std::string &Iata) {
    std::set<std::string> vunicos;
    std::vector<Vuelo*> vaux;
    std::list<Ruta>::iterator ite=rutas.begin();
    while(ite!=rutas.end()){
        vaux=ite->getVuelos();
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