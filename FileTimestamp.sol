// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract FileTimestamp {

    struct Record {
        bytes32 fileHash;
        address signer;
        uint256 timestamp;
        string fileName;
    }

    mapping(bytes32 => Record) private records;

    event FileSigned(
        bytes32 indexed fileHash,
        address indexed signer,
        uint256 timestamp,
        string fileName
    );

    function signFile(bytes32 fileHash, string calldata fileName) external {
        require(records[fileHash].timestamp == 0, "File already signed");

        records[fileHash] = Record({
            fileHash: fileHash,
            signer: msg.sender,
            timestamp: block.timestamp,
            fileName: fileName
        });

        emit FileSigned(fileHash, msg.sender, block.timestamp, fileName);
    }

    function verifyFile(bytes32 fileHash) external view returns (
        bool exists,
        address signer,
        uint256 timestamp,
        string memory fileName
    ) {
        Record memory r = records[fileHash];
        if (r.timestamp == 0) {
            return (false, address(0), 0, "");
        }
        return (true, r.signer, r.timestamp, r.fileName);
    }
}