.data
v: .word 10,8,4,5,10,4,3,10,10
.text
la t0,v
li a1,9
li a2,2
bucle:
    lw a3,0,t0
    lw a4,4,t0
    lw a5,8,t0
    mul s0,a3,a2
    add a0,a0,s0
    addi t0,t0,12
    addi a1,a1,-3
    mul s0,a4,a2
    add a0,a0,s0
    mul s0,a5,a2
    add a0,a0,s0
    blt zero,a1,bucle
