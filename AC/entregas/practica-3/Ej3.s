.data
v: .word 30,21,31,11,44,28,12,49,16,48,37
.text
lui t0,%hi(v)
li a7,1
li a0,0    #contador
addi t0,t0,%lo(v)
li a2,11 #numero de elementos del vector
li a3,37 #numero a comparar
bucle:
    lw a1,0,t0    #en a1 cargo los numeros a comparar del vector
    addi t0,t0,4
    addi a2,a2,-1
    bge a1,a3,contar
    nop
    blt zero,a2,bucle
    
    contar:
        addi a0,a0,1
        blt zero,a2,bucle
        nop
        nop
    ecall
    la t0,v
    li a2,11 #numero de elementos del vector
    li a4,3  #numero a operar
    li a0,0
    bucle2:
        lw a1,0,t0
        addi t0,t0,4
        addi a2,a2,-1
        rem a5,a1,a4
        beq zero,a5,contar2
        blt zero,a2,bucle2
        
        contar2:
            addi a0,a0,1
            blt zero,a2,bucle2
            nop
            nop
        ecall