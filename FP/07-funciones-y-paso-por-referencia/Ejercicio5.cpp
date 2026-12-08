#include<iostream>
using namespace std;
const int TMAX=3;
void vectores(int v[TMAX],int z[TMAX]){
    int i=0;
    for(i=0;i<TMAX;i++){
        if(v[i]%2!=0){
            z[i]=v[i];
        }
    }

}


int main()
{
    int v[TMAX],z[TMAX];
    for(int i=0;i<TMAX;i++){
        cout<<"Introduce elemento del vector: ";
        cin>>v[i];
    }
    vectores(v,z);
    for(int i=0;i<TMAX;i++){
        if(z[i]%2!=0){
            cout<<z[i]<<" es impar"<<endl;
        }
    }
    return 0;
}
