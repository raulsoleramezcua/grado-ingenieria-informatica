#include<iostream>
using namespace std;
void intercambio(int *a,int *b){
    int aux=*a;
    *a=*b;
    *b=aux;


}
int main()
{
    int a,b;
    cout<<"Introduce el valor de a: ";
    cin>>a;
    cout<<"Introduce el valor de b: ";
    cin>>b;
    intercambio(&a,&b);
    cout<<"Ahora a= "<<a<<" y b= "<<b;
    return 0;
}
