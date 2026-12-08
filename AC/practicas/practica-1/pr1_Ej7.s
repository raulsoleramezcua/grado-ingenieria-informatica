.data
n1: .word 1
n2: .word 2
n3: .word 3
.bss
a0: .word 0
res: .word 0
.text
la t0,n1
lw a1,0,t0
la t0,n2
lw a2,0,t0
la t0,n3
lw a3,0,t0
add a0,a1,a2
add a0,a0,a3
la t0,res
sw a0,0,t0