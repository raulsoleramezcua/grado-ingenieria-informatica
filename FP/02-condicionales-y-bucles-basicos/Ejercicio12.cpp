#include<iostream>
#include<cmath>
using namespace std;
int main()
{
    int n,c;
    int suma=0,suma2=0,producto=1,factorial=1,sumaf=0,suma3=0;
    cout<<"Introduzca un numero n: ";
    cin>>n;
    //apartado a
    for(int i=1;i<=n;i++){
        suma=suma + i;
    }
    cout<<"a = "<<suma<<endl;
    //apartado b
    for(int i=1;i<=(2*n)-1;i++){
        c=i;
        i=(2*i)-1;
        suma2=suma2 + i;
        i=c;
    }
    cout<<"b = "<<suma2<<endl;
    //apartado c
    for(int i=1;i<=n;i++){
        producto=producto * i;
    }
    cout<<"c = "<<producto<<endl;
    //apartado d
    for(int i=1;i<=n;i++){
        factorial=factorial * i;
        sumaf=sumaf+factorial;
    }
    cout<<"d = "<<sumaf<<endl;
    //apartado e
    for(int i=1;i<=n;i++){
        suma3=suma3+pow(2,i);
    }
    cout<<"e = "<<suma3<<endl;
    return 0;
}
