//
// Created by admin on 24/10/2023.
//

#ifndef EEDD_PR1B_AVL_H
#define EEDD_PR1B_AVL_H
#include "VDinamico.h"
template <typename T>
class Nodo{
public:
    Nodo<T> *izq;
    Nodo<T> *der;
    T dato;
    char bal;
    Nodo(const T &ele):  izq(0),der(0),bal(0),dato(ele){}
    Nodo(const Nodo<T> &orig): izq(orig.izq),der(orig.der),bal(orig.bal),dato(orig.dato){}
};
template <typename T>
class AVL{
private:
    Nodo<T> *raiz;
    unsigned tam=0;
    void rotDer(Nodo<T>* &nod);
    void rotIzq(Nodo<T>* &nod);
    void inorden(Nodo<T> *p,VDinamico<T*> &v);
    Nodo<T> *buscaPriv(const T &dato,Nodo<T> *p);
    int insertaPriv(Nodo<T>* &c,const T &dato);
    void destruyeArbol(Nodo<T>* &p);
    Nodo<T>* copia(Nodo<T> *p1);
    unsigned int numElementospriv(Nodo<T> *p);
    unsigned alturapriv(Nodo<T> *p);
public:
    AVL();
    AVL(const AVL<T> &av);
    AVL &operator=(const AVL<T> &av);
    bool inserta(const T &dato);
    T* buscaRecur(const T &dato);
    T* busca(const T &dato);
    VDinamico<T*> recorreInorden();
    unsigned int numElementos();
    unsigned int altura();
    ~AVL();
};
/**
 * @brief constructor por defecto de la clase AVL
 * @tparam T
 */
template <typename T>
AVL<T>::AVL():raiz(0) {

}
/**
 * @brief constructor copia de la clase AVL
 * @post llama al método privado copia para crear una copia exacta del árbol original
 * @tparam T
 * @param [in] av
 */
template <typename T>
AVL<T>::AVL(const AVL<T> &av){
    copia(raiz);
}
/**
 * @brief copia
 * @post es el método privado al que llama el constructor copia para que se cree una copia de un árbol
 * @tparam T
 * @param [in]p1 que es el puntero que apunta a raiz del árbol original
 * @return
 */
template <typename T>
Nodo<T>* AVL<T>::copia(Nodo<T> *p1) {
    if(p1){
        Nodo<T> *p2=new Nodo<T> (*p1);
        p2->izq= copia(p1->izq);
        p2->der=copia(p1->der);
        return p2;
    }
    else{
        return 0;
    }
}
/**
 * @brief destruyeArbol
 * @post método privado por el cual destruimos un árbol
 * @tparam T
 * @param[in] p ,que es un puntero que apunta a la raíz del árbol que se va a destruir
 */
template <typename T>
void AVL<T>::destruyeArbol(Nodo<T> *&p) {
    if(p){
        destruyeArbol(p->izq);
        destruyeArbol(p->der);
        delete p;
        p=0;
    }
}
/**
 * @brief destructor de la clase AVL
 * @post llama al método privado destruyeArbol para borrar el árbol en su totalidad
 * @tparam T
 */
template <typename T>
AVL<T>::~AVL() {
    destruyeArbol(raiz);
}
/**
 * @brief operator= de la clase AVL
 * @tparam T
 * @param[in] av
 * @return
 */
template <typename T>
AVL<T>& AVL<T>::operator=(const AVL<T> &av) {
    if(this!=&av){
        destruyeArbol(raiz);
        copia(raiz);
    }
}
/**
 * @brief rotIzq
 * @post hace una rotación simple a la izquierda
 * @tparam T
 * @param [in]nod
 */
template <typename T>
void AVL<T>::rotIzq(Nodo<T> *&nod) {
    Nodo<T> *q = nod, *r;
    nod = r = q->der;
    q->der = r->izq;
    r->izq = q;
    q->bal++;
    if (r->bal < 0) q->bal += -r->bal;
    r->bal++;
    if(q->bal > 0) r->bal += q->bal;
}
/**
 * @brief rotDer
 * @post hace una rotación simple a la derecha
 * @tparam T
 * @param [in]nod
 */
template <typename T>
void AVL<T>::rotDer(Nodo<T> *&nod) {
    Nodo<T> *q = nod, *l;
    nod = l = q->izq;
    q->izq = l->der;
    l->der = q;
    q->bal--;
    if (l->bal > 0) q->bal -= l->bal;
    l->bal--;
    if(q->bal < 0) l->bal -= -q->bal;
}
template <typename T>
/**
 *
 * @tparam T
 * @param[in] dato
 * @param[in] p
 * @return p ,el nodo que contiene el dato,si lo ha encontrado,y si no lo ha encontrado devuelve nullptr
 */
Nodo<T> *AVL<T>::buscaPriv(const T &dato, Nodo<T> *p) {
    if(p){
        if(dato<p->dato){
            return buscaPriv(dato,p->izq);
        }
        if(p->dato<dato){
            return buscaPriv(dato,p->der);
        }
        else{
            return p;
        }
    }else{
        return 0;
    }
}
/**
 * @brief buscaRecur
 * @post busca el dato llamando al buscaPriv utilitzando recursividad
 * @tparam T
 * @param[in] dato
 * @return toRet si ha sido encontrado o nullptr si no se ha encontrado
 */
template <typename T>
T *AVL<T>::buscaRecur(const T &dato) {
    Nodo<T> *p= buscaPriv(dato,raiz);
    T* toRet;
    if(p){
        toRet= &(p->dato);
        return toRet;
    }else{
        return 0;
    }
}
/**
 * @brief busca
 * @post busca el dato de forma iterativa
 * @tparam T
 * @param[in] dato
 * @return toRet si lo ha encontrado o nullptr si no se ha encontrado
 */
template <typename T>
T *AVL<T>::busca(const T &dato) {
    Nodo<T> *p=raiz;
    T* toRet;
    while(p){
        if(dato<p->dato){
            p=p->izq;
        }
        if(p->dato<dato){
            p=p->der;
        }
        else{
            toRet= &(p->dato);
            return toRet;
        }
    }
    return 0;
}
/**
 * @brief insertaPriv
 * @post método privado que inserta el dato en el arbol
 * @tparam T
 * @param[in] c
 * @param [in]dato
 * @return deltaH
 */
template <typename T>
int AVL<T>::insertaPriv(Nodo<T> *&c, const T &dato) {
    Nodo<T> *p = c;
    int deltaH = 0;
    if (!p){
        p = new Nodo<T>(dato);
        c = p; deltaH=1;
    }
    else if (p->dato<dato){
        if (insertaPriv(p->der, dato)){
            p->bal--;
            if (p->bal == -1) deltaH=1;
            else if (p->bal == -2) {
                if (p->der->bal == 1) rotDer(p->der);
                rotIzq(c);
            } } }
    else if (dato < p->dato){
        if (insertaPriv(p->izq, dato)){
            p->bal++;
            if (p->bal==1) deltaH = 1;
            else if (p->bal == 2){
                if (p->izq->bal == -1) rotIzq(p->izq);
                rotDer(c);
            } } }
    return deltaH;

}
/**
 * @brief inserta
 * @post método público que inserta el dato llamando a buscaPriv
 * @tparam T
 * @param dato
 * @return true si ha podido insertar el dato o false si no lo ha podido insertar
 */
template <typename T>
bool AVL<T>::inserta(const T &dato) {
    T* existe= buscaRecur(dato);
    if(existe){
        return false;
    }else{
        insertaPriv(raiz,dato);
        return true;
    }
}
/**
 * @brief numElementosPriv
 * @post método privado que recorre el árbol entero contando sus elementos
 * @tparam T
 * @param [in]p
 * @return la suma de los elementos encontrados por la izquierda y por la derecha o 0 si p es nullptr
 */
template <typename T>
unsigned int AVL<T>::numElementospriv(Nodo<T> *p) {
    if(p){
        return numElementospriv(p->izq)+ numElementospriv(p->der)+1;
    }else{
        return 0;
    }
}
/**
 * @brief numElementos
 * @post método público que llama a numElementos priv
 * @tparam T
 * @return el numero de elementos del arbol
 */
template <typename T>
unsigned int AVL<T>::numElementos() {
    return numElementospriv(raiz);
}
/**
 * @brief alturaPriv
 * @post método privado que calcula la altura del árbol
 * @tparam T
 * @param[in] p
 * @return alturaizq+1 o alturader+1
 */
template <typename T>
unsigned int AVL<T>::alturapriv(Nodo<T> *p) {
    if(!p){
        return 0;
    }
    int alturaizq= alturapriv(p->izq);
    int alturader= alturapriv(p->der);
    if(alturaizq>alturader){
        return alturaizq+1;
    }else{
        return alturader+1;
    }
}
/**
 * @brief altura
 * @post método público que llama a alturaPriv
 * @tparam T
 * @return devuelve la altura del árbol
 */
template <typename T>
unsigned int AVL<T>::altura() {
    if(raiz){
        return alturapriv(raiz)-1;
    }else{
        return 0;
    }
}
/**
 * @brief inorden
 * @post método privado que inserta los datos del árbol en un vector dinámico de entrada/salida
 * @tparam T
 * @param[in] p
 * @param [in]v
 */
template <typename T>
void AVL<T>::inorden(Nodo<T> *p, VDinamico<T *> &v) {
    if(p){
        inorden(p->izq,v);
        v.inserta(&(p->dato));
        inorden(p->der,v);
    }
}
/**
 * recorreInorden
 * @post método público que llama a inorden
 * @tparam T
 * @return devuelve un vector dinámico con todos los datos del árbol
 */
template <typename T>
VDinamico<T *> AVL<T>::recorreInorden() {
    VDinamico<T*> v;
    inorden(raiz,v);
    return v;
}
#endif //EEDD_PR1B_AVL_H
