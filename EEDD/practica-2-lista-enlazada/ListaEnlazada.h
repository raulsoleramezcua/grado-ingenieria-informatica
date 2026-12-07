//
// Created by Raúl on 12/10/2023.
//

#ifndef EEDD_PR1B_LISTAENLAZADA_H
#define EEDD_PR1B_LISTAENLAZADA_H
#include <stdexcept>
template<class T>
class ListaEnlazada {
    template<class U>
            class Nodo{
            public:
                U dato;
                Nodo *sig;
                Nodo(const U &_dato,Nodo *_sig=0):dato(_dato),sig(_sig){}
                ~Nodo(){}
            };
private:
    Nodo<T> *cabecera,*cola;
public:
    unsigned tam;
    class Iterador{
    public:
        Nodo<T> *nodo;
        Iterador(Nodo<T> *_nodo=0):nodo(_nodo){}
        bool fin(){return nodo==0;}
        void siguiente(){nodo=nodo->sig;}
        T &dato(){return nodo->dato;}
        ~Iterador(){}
    };
    ListaEnlazada();
    ~ListaEnlazada();
    ListaEnlazada(const ListaEnlazada<T> &li);
    ListaEnlazada &operator=(const ListaEnlazada<T> &li);
    T &inicio();
    T &fin();
    Iterador iterador() const;
    void insertaIni(const T &_dato);
    void insertaFin(const T &_dato);
    void inserta(Iterador &p,const T &_dato);
    void insertaDetras(Iterador &p,const T &_dato);
    void borrarIni();
    void borrarFin();
    void borra(Iterador &ite);
    int tama(){return tam;}
    ListaEnlazada<T>&concatena(const ListaEnlazada<T> &li);
    ListaEnlazada<T> operator+(const ListaEnlazada<T> &li);
};
/**
 * @brief constructor por defecto de la clase ListaEnlazada
 * @post inicializa los punteros a nullptr y el tamaño de la lista a 0
 * @tparam T
 */
template<typename T>
ListaEnlazada<T>::ListaEnlazada():cabecera(0),cola(0),tam(0) {

}
/**
 * @brief constructor copia de la clase ListaEnlazada
 * @post crea una nueva lista a partir de otra existente
 * @tparam T
 * @param[in] li
 */
template <typename T>
ListaEnlazada<T>::ListaEnlazada(const ListaEnlazada<T> &li) {
    Nodo<T> *aux=li.cabecera;
    cabecera=0;
    cola=0;
    tam=li.tam;
    while(aux){
        Nodo<T> *nuevo;
        nuevo=new Nodo<T>(aux->dato,0);
        if(cabecera==0){
            cabecera=nuevo;
        }
        if(cola!=0){
            cola->sig=nuevo;
        }
        cola=nuevo;
        aux=aux->sig;
    }
}
/**
 * @brief operator=
 * @tparam T
 * @param[in] li
 * @return devuelve la lista con los valores asignados de la lista que se le pasa por cabecera
 */
template<typename T>
ListaEnlazada<T> &ListaEnlazada<T>::operator=(const ListaEnlazada<T> &li) {
    if(this!=&li){
        if(cabecera){
            Nodo<T> *dtborrar=cabecera;
            while(dtborrar){
                cabecera=cabecera->sig;
                delete dtborrar;
                dtborrar=cabecera;
            }
            cola=0;
        }
        Nodo<T> *nod=li.cabecera;
        cabecera=0;
        cola=0;
        tam=li.tam;
        while(nod){
            Nodo<T> *dtnuevo;
            dtnuevo=new Nodo<T>(nod->dato,0);
            if(cabecera==0){
                cabecera=dtnuevo;
            }
            if(cola!=0){
                cola->sig=dtnuevo;
            }
            cola=dtnuevo;
            nod=nod->sig;
        }
    }
    return (*this);
}
/**
 * @brief inicio
 * @post devuelve,si existe,el primer dato de la lista,si no existe entonces lanza una excepción
 * @tparam T
 * @return cabecera,el primer dato de la lista
 */
template<typename T>
T &ListaEnlazada<T>::inicio() {
    if(!cabecera){
        throw std::invalid_argument("El primer elemento no existe");
    }
    return cabecera->dato;
}
/**
 * @brief fin
 * @post devuelve,si existe,el último dato de la lista,si no existe lanza una excepción
 * @tparam T
 * @return cola,el último dato de la lista
 */
template<typename T>
T &ListaEnlazada<T>::fin() {
    if(!cola){
        throw std::invalid_argument("El ultimo elemento no existe");
    }
    return cola->dato;
}
/**
 * @brief iterador
 * @post devuelve el iterador apuntando ya al primer dato de la lista(cabecera)
 * @tparam T
 * @return Iterador(cabecera),devuelve un objeto de tipo iterador,este tiene un atributo nodo el cual estará apuntando a cabecera
 */
template<typename T>
typename ListaEnlazada<T>::Iterador ListaEnlazada<T>::iterador() const {
    return Iterador (cabecera);
}
/**
 * @brief insertaIni,inserta al inicio de la lista
 * @tparam T
 * @param[in] _dato
 */
template<typename T>
void ListaEnlazada<T>::insertaIni(const T &_dato) {
    Nodo<T> *dtnuevo;
    dtnuevo=new Nodo<T>(_dato,cabecera);
    if(cola==0){
        cola=dtnuevo;
    }
    cabecera=dtnuevo;
    tam++;
}
/**
 * @brief inserta por el final
 * @tparam T
 * @param[in] _dato
 */
template<typename T>
void ListaEnlazada<T>::insertaFin(const T &_dato) {
    Nodo<T> *dtnuevo;
    dtnuevo=new Nodo<T>(_dato,0);
    if(cabecera==0){
        cabecera=dtnuevo;
    }
    if(cola!=0){
        cola->sig=dtnuevo;
    }
    cola=dtnuevo;
    tam++;
}
/**
 * @brief inserta un dato en la lista
 * @post el dato se inserta en la posición anterior a la posición proporcionada por la cabecera
 * @tparam T
 * @param[in] p posicion dada
 * @param[in] _dato el dato a insertar
 */
template<typename T>
void ListaEnlazada<T>::inserta(ListaEnlazada::Iterador &p, const T &_dato) {
    if(!p.fin()){
        tam++;
        if(p.nodo==cabecera){
            insertaIni(_dato);
            return;
        }
        Nodo<T> *anterior=0;
        anterior=cabecera;
        while(anterior->sig!=p.nodo){
            anterior=anterior->sig;
        }
        Nodo<T> *dtnuevo;
        dtnuevo=new Nodo<T>(_dato,p.nodo);
        anterior->sig=dtnuevo;
    }
}
/**
 * @brief inserta un dato en la lista
 * @post inserta el dato en la posicion posterior a la proporcionada por la cabecera
 * @tparam T
 * @param[in] p posicion dada
 * @param [in]_dato el dato a insertar
 */
template<typename T>
void ListaEnlazada<T>::insertaDetras(ListaEnlazada::Iterador &p, const T &_dato) {
    if(!p.fin()){
        tam++;
        Nodo<T> *dtnuevo;
        dtnuevo=new Nodo<T>(_dato,p.nodo->sig);
        p.nodo->sig=dtnuevo;
        if(p.nodo==cola){
            cola=dtnuevo;
        }
    }
}
/**
 * @brief borraIni,borra el primer dato de la lista
 * @tparam T
 */
template<typename T>
void ListaEnlazada<T>::borrarIni() {
    if(cabecera){
        Nodo<T> *dtborrado=cabecera;
        cabecera=cabecera->sig;
        delete dtborrado;
        tam--;
    }
    else{
        cola=0;
    }
}
/**
 * @brief borra el último dato de la lista
 * @tparam T
 */
template<typename T>
void ListaEnlazada<T>::borrarFin() {
    Nodo<T> *ant=0;
    if(cabecera!=cola){
        ant=cabecera;
        while(ant->sig!=cola){
            ant=ant->sig;
        }
        delete cola;
        ant->sig=0;
        cola=ant;
        tam--;
    }else{
        if(cabecera){
            delete cabecera;
            cabecera=0;
            cola=0;
            tam=0;
        }
    }
}
/**
 * @brief borra un dato de la lista
 * @post borra el dato al que apunta el atributo nodo del iterador que se pasa por cabecera
 * @tparam T
 * @param[in] ite
 */
template<typename T>
void ListaEnlazada<T>::borra(ListaEnlazada::Iterador &ite) {
    Nodo<T> *ant;
    if(!ite.fin()){
        tam--;
        if(ite.nodo==cabecera){
            borrarIni();
            return;
        }
        if(ite.nodo==cola){
            borrarFin();
            return;
        }
        ant=cabecera;
        while(ant->sig!=ite.nodo){
            ant=ant->sig;
        }
        ant->sig=ite.nodo->sig;
        delete ite.nodo;
    }
}
/**
 * @brief concatena
 * @post obtiene una lista nueva como combinación de otras dos
 * @tparam T
 * @param[in] li
 * @return toRet,la nueva lista que es la combinación de las otras dos
 */
template<typename T>
ListaEnlazada<T> &ListaEnlazada<T>::concatena(const ListaEnlazada<T> &li) {
    Nodo<T> *a=li.cabecera;
    while(a){
        Nodo<T> *dtnuevo;
        this->tam++;
        dtnuevo=new Nodo<T>(a->dato,0);
        if(this->cabecera==0){
            this->cabecera=dtnuevo;
        }
        if(this->cola!=0){
            this->cola->sig=dtnuevo;
        }
        this->cola=dtnuevo;

        a=a->sig;
    }
    return *this;
}
/**
 * @brief operator+
 * @post devuelve una nueva lista como combinación de otras dos
 * @tparam T
 * @param[in] li
 * @return
 */
template<typename T>
ListaEnlazada<T> ListaEnlazada<T>::operator+(const ListaEnlazada<T> &li) {
    ListaEnlazada<T> toRet(*this);
    Nodo<T> *p=li.cabecera;
    while(p){
        Nodo<T> *nuevo;
        toRet.tam++;
        nuevo=new Nodo<T>(p->dato,toRet.cola,0);
        if(toRet.cabecera==0){
            toRet.cabecera=nuevo;
        }
        if(toRet.cola!=0){
            toRet.cola->sig=nuevo;
        }
        toRet.cola=nuevo;
        p=p->sig;
    }
    return toRet;
}
/**
 * @brief Destructor de la clase ListaEnlazada
 * @tparam T
 */
template<typename T>
ListaEnlazada<T>::~ListaEnlazada(){
    if(cabecera){
        Nodo<T> *dtborrado=cabecera;
        while(dtborrado){
            cabecera=cabecera->sig;
            delete dtborrado;
            dtborrado=cabecera;
        }
        cola=0;
    }
}
#endif //EEDD_PR1B_LISTAENLAZADA_H
