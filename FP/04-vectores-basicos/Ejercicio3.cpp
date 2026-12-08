#include<iostream>
using namespace std;
int main()
{
    int v[]={1,2,3,4,5};
    int suma;
    suma=0;
    for(int i=0;i<5;i++){
        suma=suma + v[i];
    }
    cout<<"la suma de los elementos del vector es: "<<suma<<endl;
return 0;
}
